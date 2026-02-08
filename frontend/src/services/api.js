import axios from 'axios';

const api = axios.create({
    baseURL: '/api',
    headers: {
        'Content-Type': 'application/json'
    }
});

export const videoApi = {
    upload: (file, onProgress) => {
        const formData = new FormData();
        formData.append('file', file);

        return api.post('/videos', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            },
            onUploadProgress: onProgress
        });
    },

    getVideo: (id) => api.get(`/videos/${id}`),

    getStreamUrl: (id) => `/api/videos/${id}/stream`
};

export const jobApi = {
    createJob: (videoId, jobData) => api.post(`/videos/${videoId}/jobs`, jobData),

    getJob: (jobId) => api.get(`/jobs/${jobId}`),

    getFrames: (jobId) => api.get(`/jobs/${jobId}/frames`),

    getPdfUrl: (jobId) => `/api/jobs/${jobId}/pdf`,

    getAssetUrl: (assetId) => `/api/assets/${assetId}`
};

export default api;
