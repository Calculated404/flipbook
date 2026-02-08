import React from 'react';
import { Routes, Route } from 'react-router-dom';
import UploadPage from './pages/UploadPage';
import VideoDetailPage from './pages/VideoDetailPage';
import ResultsPage from './pages/ResultsPage';

function App() {
    return (
        <div className="app">
            <Routes>
                <Route path="/" element={<UploadPage />} />
                <Route path="/video/:videoId" element={<VideoDetailPage />} />
                <Route path="/results/:jobId" element={<ResultsPage />} />
            </Routes>
        </div>
    );
}

export default App;
