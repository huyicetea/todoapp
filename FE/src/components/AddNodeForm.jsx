import React, { useState } from 'react';
import nodeService from '../services/nodeService';

function AddNodeForm({ onAddSuccess }) {
    const [title, setTitle] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!title.trim()) return;

        try {
            // BE của ông cần title, còn parentId có thể để null nếu là root
            await nodeService.createNode({ title: title, completed: false });
            setTitle(''); // Xóa trắng ô nhập sau khi thêm
            onAddSuccess(); // Load lại danh sách
        } catch (err) {
            alert("Không thêm được rồi, check lại BE đi ông giáo!");
        }
    };

    return (
            <form onSubmit={handleSubmit} className="mb-4 p-3 bg-light rounded shadow-sm">
                <label className="form-label fw-bold text-primary">Tạo nhiệm vụ mới</label>
                <div className="input-group">
                    <input 
                        type="text" 
                        className="form-control border-primary" 
                        placeholder="Nhập tên task và nhấn Enter..." 
                        value={title}
                        onChange={(e) => setTitle(e.target.value)}
                    />
                    <button className="btn btn-primary px-4" type="submit">
                        <strong>+</strong> Thêm
                    </button>
                </div>
            </form>
        );
}

export default AddNodeForm;