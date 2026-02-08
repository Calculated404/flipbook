import React, { useEffect, useRef, useState } from 'react';
import { PageFlip } from 'page-flip';
import { jobApi } from '../services/api';

function FlipbookPreview({ frames }) {
    const flipbookRef = useRef(null);
    const pageFlipRef = useRef(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [isPlaying, setIsPlaying] = useState(false);
    const [speed, setSpeed] = useState(200); // ms per page
    const playIntervalRef = useRef(null);

    useEffect(() => {
        if (flipbookRef.current && frames.length > 0) {
            // Initialize PageFlip
            const pageFlip = new PageFlip(flipbookRef.current, {
                width: 400,
                height: 600,
                size: 'stretch',
                minWidth: 200,
                maxWidth: 800,
                minHeight: 300,
                maxHeight: 1200,
                showCover: true,
                flippingTime: 500,
                usePortrait: true,
                startPage: 0,
                drawShadow: true,
                autoSize: true,
                maxShadowOpacity: 0.5,
                mobileScrollSupport: false
            });

            pageFlip.loadFromHTML(document.querySelectorAll('.flipbook-page'));

            pageFlip.on('flip', (e) => {
                setCurrentPage(e.data);
            });

            pageFlipRef.current = pageFlip;

            return () => {
                if (playIntervalRef.current) {
                    clearInterval(playIntervalRef.current);
                }
            };
        }
    }, [frames]);

    const handlePlayPause = () => {
        if (isPlaying) {
            clearInterval(playIntervalRef.current);
            setIsPlaying(false);
        } else {
            setIsPlaying(true);
            playIntervalRef.current = setInterval(() => {
                if (pageFlipRef.current) {
                    const currentPageNum = pageFlipRef.current.getCurrentPageIndex();
                    const totalPages = frames.length;

                    if (currentPageNum >= totalPages - 1) {
                        pageFlipRef.current.flip(0);
                    } else {
                        pageFlipRef.current.flipNext();
                    }
                }
            }, speed);
        }
    };

    const handleSpeedChange = (newSpeed) => {
        setSpeed(newSpeed);
        if (isPlaying) {
            clearInterval(playIntervalRef.current);
            playIntervalRef.current = setInterval(() => {
                if (pageFlipRef.current) {
                    const currentPageNum = pageFlipRef.current.getCurrentPageIndex();
                    const totalPages = frames.length;

                    if (currentPageNum >= totalPages - 1) {
                        pageFlipRef.current.flip(0);
                    } else {
                        pageFlipRef.current.flipNext();
                    }
                }
            }, newSpeed);
        }
    };

    const handlePrevious = () => {
        if (pageFlipRef.current) {
            pageFlipRef.current.flipPrev();
        }
    };

    const handleNext = () => {
        if (pageFlipRef.current) {
            pageFlipRef.current.flipNext();
        }
    };

    return (
        <div className="flipbook-container">
            <div ref={flipbookRef} style={{ margin: '0 auto' }}>
                {frames.map((frame) => (
                    <div key={frame.sequenceNumber} className="flipbook-page" data-density="hard">
                        <div style={{
                            width: '100%',
                            height: '100%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            background: 'white',
                            position: 'relative'
                        }}>
                            <img
                                src={jobApi.getAssetUrl(frame.frameUrl?.split('/').pop())}
                                alt={`Frame ${frame.sequenceNumber}`}
                                style={{
                                    maxWidth: '100%',
                                    maxHeight: '100%',
                                    objectFit: 'contain'
                                }}
                            />
                            <div style={{
                                position: 'absolute',
                                bottom: '10px',
                                right: '10px',
                                background: 'rgba(0, 0, 0, 0.6)',
                                color: 'white',
                                padding: '4px 8px',
                                borderRadius: '4px',
                                fontSize: '12px'
                            }}>
                                {frame.sequenceNumber}
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            <div className="flipbook-controls">
                <button className="btn btn-secondary" onClick={handlePrevious}>
                    ⏮️ Previous
                </button>

                <button className="btn btn-primary" onClick={handlePlayPause}>
                    {isPlaying ? '⏸️ Pause' : '▶️ Play'}
                </button>

                <button className="btn btn-secondary" onClick={handleNext}>
                    Next ⏭️
                </button>

                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                    <label style={{ fontSize: '0.9rem' }}>Speed:</label>
                    <select
                        value={speed}
                        onChange={(e) => handleSpeedChange(parseInt(e.target.value))}
                        style={{ padding: '0.5rem', borderRadius: '4px', border: '2px solid #e0e0e0' }}
                    >
                        <option value="400">Slow</option>
                        <option value="200">Normal</option>
                        <option value="100">Fast</option>
                        <option value="50">Very Fast</option>
                    </select>
                </div>
            </div>

            <div style={{ textAlign: 'center', marginTop: '1rem', color: '#666' }}>
                <p>Page {currentPage + 1} of {frames.length}</p>
                <p style={{ fontSize: '0.9rem', marginTop: '0.5rem' }}>
                    Click and drag to flip pages manually
                </p>
            </div>
        </div>
    );
}

export default FlipbookPreview;
