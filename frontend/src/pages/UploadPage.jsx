import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { videoApi } from '../services/api';

function UploadPage() {
    const [file, setFile] = useState(null);
    const [uploading, setUploading] = useState(false);
    const [uploadProgress, setUploadProgress] = useState(0);
    const [error, setError] = useState(null);
    const [dragging, setDragging] = useState(false);
    const navigate = useNavigate();

    const handleDragOver = (e) => {
        e.preventDefault();
        setDragging(true);
    };

    const handleDragLeave = () => {
        setDragging(false);
    };

    const handleDrop = (e) => {
        e.preventDefault();
        setDragging(false);

        const droppedFile = e.dataTransfer.files[0];
        if (droppedFile && droppedFile.type.startsWith('video/')) {
            setFile(droppedFile);
            setError(null);
        } else {
            setError('Please drop a valid video file (mp4, mov, avi)');
        }
    };

    const handleFileSelect = (e) => {
        const selectedFile = e.target.files[0];
        if (selectedFile) {
            setFile(selectedFile);
            setError(null);
        }
    };

    const handleUpload = async () => {
        if (!file) {
            setError('Please select a file first');
            return;
        }

        setUploading(true);
        setError(null);

        try {
            const response = await videoApi.upload(file, (progressEvent) => {
                const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total);
                setUploadProgress(percentCompleted);
            });

            // Redirect to video detail page
            navigate(`/video/${response.data.id}`);
        } catch (err) {
            console.error('Upload failed:', err);
            setError(err.response?.data?.message || 'Upload failed. Please try again.');
            setUploading(false);
        }
    };

    return (
        <div className="container">
            <div className="header">
                <h1>🎬 Flipbook Maker</h1>
                <p>Transform your videos into print-ready flipbooks</p>
            </div>

            <div className="card">
                <h2 style={{ marginBottom: '1.5rem', color: '#667eea' }}>Upload Your Video</h2>

                <div
                    className={`upload-zone ${dragging ? 'dragging' : ''}`}
                    onDragOver={handleDragOver}
                    onDragLeave={handleDragLeave}
                    onDrop={handleDrop}
                    onClick={() => document.getElementById('file-input').click()}
                >
                    <div className="upload-icon">📁</div>
                    <h3>{file ? file.name : 'Drag & drop your video here'}</h3>
                    <p style={{ color: '#888', marginTop: '0.5rem' }}>
                        or click to browse (mp4, mov, avi - max 100MB)
                    </p>
                    <input
                        id="file-input"
                        type="file"
                        accept="video/mp4,video/quicktime,video/x-msvideo"
                        onChange={handleFileSelect}
                        style={{ display: 'none' }}
                    />
                </div>

                {error && (
                    <div className="error-message">
                        {error}
                    </div>
                )}

                {uploading && (
                    <div style={{ marginTop: '2rem' }}>
                        <p style={{ textAlign: 'center', marginBottom: '0.5rem' }}>
                            Uploading... {uploadProgress}%
                        </p>
                        <div className="progress-bar">
                            <div className="progress-fill" style={{ width: `${uploadProgress}%` }}></div>
                        </div>
                    </div>
                )}

                {file && !uploading && (
                    <div style={{ marginTop: '2rem', textAlign: 'center' }}>
                        <button className="btn btn-primary" onClick={handleUpload}>
                            Upload & Continue
                        </button>
                    </div>
                )}
            </div>

            <div className="card" style={{ background: 'rgba(255, 255, 255, 0.9)' }}>
                <h3 style={{ marginBottom: '1rem', color: '#667eea' }}>How it works</h3>
                <ol style={{ paddingLeft: '1.5rem', lineHeight: '1.8' }}>
                    <li>Upload your video (short clips work best)</li>
                    <li>Customize frame count, card size, and binding margin</li>
                    <li>Generate a print-ready PDF with 6 frames per sheet</li>
                    <li>Preview your flipbook with realistic page-flip animation</li>
                    <li>Download, print, cut, and flip!</li>
                </ol>
            </div>
        </div>
    );
}

export default UploadPage;
