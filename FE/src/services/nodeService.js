import axiosClient from "../api/axiosClient";

const nodeService = {
    getAllNodes: () => {
        return axiosClient.get('/nodes');
    },
    deleteNode: (id) => {
        return axiosClient.delete(`/nodes/${id}`);
    },
    // Hàm thêm mới đây ông nhé
// Sửa lại hàm này trong nodeService.js
    createNode: (data) => {
        return axiosClient.post('/nodes', { 
            title: data.title, 
            parentId: data.parentId || null, 
            completed: false 
        });
    },
    updateNode: (id, nodeData) => {
    return axiosClient.put(`/nodes/${id}`, nodeData);
    }
};

export default nodeService;