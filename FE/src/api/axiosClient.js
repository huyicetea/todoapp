import axios from 'axios';

const axiosClient = axios.create({
    baseURL: 'http://localhost:8080/api', // Địa chỉ Backend 
    headers: {
        'Content-Type': 'application/json',
    },
});

// Interceptor: Tự động đính Token vào mọi request gửi đi
axiosClient.interceptors.request.use((config) => {
    const token = localStorage.getItem('token'); // Lấy token đã lưu trong máy
    if (token) {
        config.headers.Authorization = `Bearer ${token}`; // Kèn vào Header
    }
    return config;
}, (error) => {
    return Promise.reject(error);
});

export default axiosClient;