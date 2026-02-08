import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { videoApi, jobApi } from '../services/api';

function VideoDetailPage() {
    const { videoId } = useParams();
    const navigate = useNavigate();
    const [video, setVideo] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [processing, setProcessing] = useState(false);

    // Job settings
    const [frameCount, setFrameCount] = useState(24);
    const [cardWidth, setCardWidth] = useState(50);
    const [cardHeight, setCardHeight] = useState(75);
    const [bindingMargin, setBindingMargin] = useState(5);
    const [paperSize, setPaperSize] = useState('A4');

    useEffect(() => {
        loadVideo();
    }, [videoId]);

    const loadVideo = async () => {
        try {
            const response = await videoApi.getVideo(videoId);
            setVideo(response.data);
            setLoading(false);
        } catch (err) {
            console.error('Failed to load video:', err);
            setError('Failed to load video');
            setLoading(false);
        }
    };

    const handleGenerate = async () => {
        setProcessing(true);
        setError(null);

        try {
            const jobData = {
                frameCount: parseInt(frameCount),
                cardWidthMm: parseFloat(cardWidth),
                cardHeightMm: parseFloat(cardHeight),
                bindingMarginMm: parseFloat(bindingMargin),
                paperSize: paperSize
            };

            const response = await jobApi.createJob(videoId, jobData);
            const jobId = response.data.id;

            // Poll for job completion
            pollJobStatus(jobId);
        } catch (err) {
            console.error('Failed to create job:', err);
            setError(err.response?.data?.message || 'Failed to create job');
            setProcessing(false);
        }
    };

    const pollJobStatus = async (jobId) => {
        const maxAttempts = 60; // 5 minutes max
        let attempts = 0;

        const poll = async () => {
            try {
                const response = await jobApi.getJob(jobId);
                const job = response.data;

                if (job.status === 'COMPLETED') {
                    navigate(`/results/${jobId}`);
                } else if (job.status === 'FAILED') {
                    setError(job.errorMessage || 'Job processing failed');
                    setProcessing(false);
                } else if (attempts < maxAttempts) {
                    attempts++;
                    setTimeout(poll, 5000); // Poll every 5 seconds
                } else {
                    setError('Job processing timed out');
                    setProcessing(false);
                }
            } catch (err) {
                console.error('Failed to poll job status:', err);
                setError('Failed to check job status');
                setProcessing(false);
            }
        };

        poll();
    };

    if (loading) {
        return (
            <div className="container">
                <div className="loading">
                    <div className="spinner"></div>
                    <p>Loading video...</p>
                </div>
            </div>
        );
    }

    if (error && !video) {
        return (
            <div className="container">
                <div className="card">
                    <div className="error-message">{error}</div>
                </div>
            </div>
        );
    }

    return (
        <div className="container">
            <div className="header">
                <h1>🎬 Configure Your Flipbook</h1>
                <p>{video.originalFilename}</p>
            </div>

            <div className="card">
                <h2 style={{ marginBottom: '1rem', color: '#667eea' }}>Video Preview</h2>
                <div className="video-player">
                    <video controls src={videoApi.getStreamUrl(videoId)}>
                        Your browser does not support the video tag.
                    </video>
                </div>
                <div style={{ textAlign: 'center', marginTop: '1rem', color: '#666' }}>
                    <p>Duration: {video.durationSeconds ? `${parseFloat(video.durationSeconds).toFixed(1)}s` : 'Unknown'}</p>
                    <p>Size: {(video.fileSize / (1024 * 1024)).toFixed(2)} MB</p>
                </div>
            </div>

            <div className="card">
                <h2 style={{ marginBottom: '1.5rem', color: '#667eea' }}>Flipbook Settings</h2>

                <div className="controls-grid">
                    <div className="form-group">
                        <label>
                            Number of Frames: {frameCount}
                        </label>
                        <input
                            type="range"
                            min="10"
                            max="200"
                            value={frameCount}
                            onChange={(e) => setFrameCount(e.target.value)}
                            style={{ width: '100%' }}
                        />
                        <small style={{ color: '#888' }}>More frames = smoother animation</small>
                    </div>

                    <div className="form-group">
                        <label>Card Width (mm)</label>
                        <input
                            type="number"
                            min="10"
                            max="200"
                            value={cardWidth}
                            onChange={(e) => setCardWidth(e.target.value)}
                        />
                    </div>

                    <div className="form-group">
                        <label>Card Height (mm)</label>
                        <input
                            type="number"
                            min="10"
                            max="200"
                            value={cardHeight}
                            onChange={(e) => setCardHeight(e.target.value)}
                        />
                    </div>

                    <div className="form-group">
                        <label>Binding Margin (mm)</label>
                        <input
                            type="number"
                            min="0"
                            max="50"
                            value={bindingMargin}
                            onChange={(e) => setBindingMargin(e.target.value)}
                        />
                        <small style={{ color: '#888' }}>Space reserved for binding edge</small>
                    </div>

                    <div className="form-group">
                        <label>Paper Size</label>
                        <select value={paperSize} onChange={(e) => setPaperSize(e.target.value)}>
                            <option value="A4">A4 (210 × 297 mm)</option>
                            <option value="LETTER">Letter (8.5 × 11 in)</option>
                        </select>
                    </div>
                </div>

                {error && (
                    <div className="error-message">
                        {error}
                    </div>
                )}

                <div style={{ marginTop: '2rem', textAlign: 'center' }}>
                    <button
                        className="btn btn-primary"
                        onClick={handleGenerate}
                        disabled={processing}
                        style={{ opacity: processing ? 0.6 : 1 }}
                    >
                        {processing ? 'Processing...' : 'Generate Flipbook'}
                    </button>
                </div>

                {processing && (
                    <div style={{ marginTop: '2rem' }}>
                        <div className="loading">
                            <div className="spinner"></div>
                            <p>Extracting frames and generating PDF...</p>
                            <p style={{ color: '#888', fontSize: '0.9rem' }}>This may take a minute</p>
                        </div>
                    </div>
                )}
            </div>

            <div className="card" style={{ background: 'rgba(255, 255, 255, 0.9)' }}>
                <h3 style={{ marginBottom: '1rem', color: '#667eea' }}>💡 Tips</h3>
                <ul style={{ paddingLeft: '1.5rem', lineHeight: '1.8' }}>
                    <li>Standard flipbook size: 50×75mm works great</li>
                    <li>24-48 frames is ideal for most short clips</li>
                    <li>Add 5mm binding margin to prevent content being hidden</li>
                    <li>Each PDF sheet contains exactly 6 frames with crop marks</li>
                </ul>
            </div>
        </div>
    );
}

export default VideoDetailPage;
