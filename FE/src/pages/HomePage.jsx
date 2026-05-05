import React, { useEffect, useState } from 'react';
import nodeService from '../services/nodeService';
import TodoNode from '../components/TodoNode';
import AddNodeForm from '../components/AddNodeForm';

function HomePage() {
    const [nodes, setNodes] = useState([]);

    const fetchNodes = async () => {
        try {
            const response = await nodeService.getAllNodes();
            // Nếu Backend trả về trực tiếp mảng thì dùng response.data
            // Nếu dùng Pageable thì dùng response.data.content
            setNodes(response.data); 
        } catch (err) {
            console.error("Lỗi lấy dữ liệu", err);
        }
    };

    useEffect(() => {
        fetchNodes();
    }, []);

    // THÊM HÀM NÀY VÀO ĐỂ KHÔNG BỊ LỖI DEFINED
    const handleLogout = () => {
        localStorage.removeItem('token');
        window.location.href = '/login';
    };

    return (
        <div className="container py-5">
            <div className="row justify-content-center">
                <div className="col-lg-8">
                    <div className="d-flex justify-content-between align-items-center mb-4">
                        <h1 className="display-6 fw-bold text-dark">📝 My Todo Tree</h1>
                        <button className="btn btn-sm btn-outline-secondary" onClick={handleLogout}>Đăng xuất</button>
                    </div>
                    
                    <AddNodeForm onAddSuccess={fetchNodes} />
                    
                    <div className="todo-list-container p-3 bg-white rounded shadow-sm">
                        {/* Dùng Optional Chaining để phòng hờ nodes bị null */}
                        {nodes && nodes.length > 0 ? (
                            nodes.map(node => (
                                <TodoNode key={node.id} node={node} onDeleteSuccess={fetchNodes} />
                            ))
                        ) : (
                            <div className="text-center py-5">
                                <p className="text-muted">Chưa có nhiệm vụ nào. Thêm một cái gì đó đi!</p>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}

export default HomePage;