import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { jobApi } from '../services/api';
import FlipbookPreview from '../components/FlipbookPreview';

function ResultsPage() {
    const { jobId } = useParams();
    const [job, setJob] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        loadJob();
    }, [jobId]);

    const loadJob = async () => {
        try {
            const response = await jobApi.getJob(jobId);
            setJob(response.data);
            setLoading(false);
        } catch (err) {
            console.error('Failed to load job:', err);
            setError('Failed to load results');
            setLoading(false);
        }
    };

    if (loading) {
        return (
            <div className="container">
                <div className="loading">
                    <div className="spinner"></div>
                    <p>Loading results...</p>
                </div>
            </div>
        );
    }

    if (error || !job) {
        return (
            <div className="container">
                <div className="card">
                    <div className="error-message">{error || 'Job not found'}</div>
                    <div style={{ marginTop: '1rem', textAlign: 'center' }}>
                        <Link to="/" className="btn btn-secondary">Back to Upload</Link>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="container">
            <div className="header">
                <h1>🎉 Your Flipbook is Ready!</h1>
                <p>Download the PDF and bring it to life</p>
            </div>

            <div className="card">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
                    <div>
                        <h2 style={{ color: '#667eea', marginBottom: '0.5rem' }}>Job #{job.id}</h2>
                        <span className={`status-badge status-${job.status.toLowerCase()}`}>
                            {job.status}
                        </span>
                    </div>
                    <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
                        <a
                            href={jobApi.getPdfUrl(jobId)}
                            className="btn btn-primary"
                            download
                        >
                            📥 Download PDF
                        </a>
                        <Link to={`/video/${job.videoId}`} className="btn btn-secondary">
                            🔄 Generate New Version
                        </Link>
                    </div>
                </div>

                <div style={{ marginTop: '2rem', padding: '1rem', background: '#f8f9fa', borderRadius: '8px' }}>
                    <h3 style={{ marginBottom: '1rem', color: '#555' }}>Settings Used</h3>
                    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem' }}>
                        <div>
                            <strong>Frames:</strong> {job.frameCount}
                        </div>
                        <div>
                            <strong>Card Size:</strong> {job.cardWidthMm}×{job.cardHeightMm} mm
                        </div>
                        <div>
                            <strong>Binding Margin:</strong> {job.bindingMarginMm} mm
                        </div>
                        <div>
                            <strong>Paper Size:</strong> {job.paperSize}
                        </div>
                    </div>
                </div>
            </div>

            {job.frames && job.frames.length > 0 && (
                <>
                    <div className="card">
                        <h2 style={{ marginBottom: '1.5rem', color: '#667eea' }}>📖 Interactive Preview</h2>
                        <FlipbookPreview frames={job.frames} />
                    </div>

                    <div className="card">
                        <h2 style={{ marginBottom: '1.5rem', color: '#667eea' }}>🖼️ All Frames</h2>
                        <div className="frame-grid">
                            {job.frames.map((frame) => (
                                <div key={frame.sequenceNumber} className="frame-item">
                                    <img
                                        src={jobApi.getAssetUrl(frame.thumbnailUrl.split('/').pop())}
                                        alt={`Frame ${frame.sequenceNumber}`}
                                    />
                                    <div className="frame-number">
                                        Frame {frame.sequenceNumber}
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                </>
            )}

            <div className="card" style={{ background: 'rgba(255, 255, 255, 0.9)' }}>
                <h3 style={{ marginBottom: '1rem', color: '#667eea' }}>📋 Next Steps</h3>
                <ol style={{ paddingLeft: '1.5rem', lineHeight: '1.8' }}>
                    <li>Download the PDF above</li>
                    <li>Print on cardstock (recommended: 200-300 gsm)</li>
                    <li>Cut along the crop marks</li>
                    <li>Stack the cards in order (check the sequence numbers)</li>
                    <li>Bind or clip the left edge (where the binding margin is)</li>
                    <li>Flip through and enjoy your creation! 🎬</li>
                </ol>
            </div>

            <div style={{ textAlign: 'center', marginTop: '2rem' }}>
                <Link to="/" className="btn btn-secondary">
                    ← Create Another Flipbook
                </Link>
            </div>
        </div>
    );
}

export default ResultsPage;
