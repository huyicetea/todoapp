import axiosClient from "../api/axiosClient";

const authService = {
    login: (username, password) => {
        return axiosClient.post('/auth/login', { username, password });
    }
};

export default authService;