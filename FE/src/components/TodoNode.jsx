import React, { useState } from 'react';
import nodeService from '../services/nodeService';

function TodoNode({ node, onDeleteSuccess }) {
    const [isEditing, setIsEditing] = useState(false);
    const [editTitle, setEditTitle] = useState(node.title);
    const [showAddChild, setShowAddChild] = useState(false);
    const [childTitle, setChildTitle] = useState('');
    const [childWeight, setChildWeight] = useState(1.0);
    const [childDeadline, setChildDeadline] = useState('');

    const handleToggleComplete = async () => {
        try {
            await nodeService.updateNode(node.id, {
                ...node,
                completed: !node.completed
            });
            onDeleteSuccess();
        } catch (err) {
            console.error("Không cập nhật được trạng thái!");
        }
    };

    const handleDelete = async () => {
        if (window.confirm(`Xóa "${node.title}" chứ ông giáo?`)) {
            try {
                await nodeService.deleteNode(node.id);
                onDeleteSuccess();
            } catch (err) {
                alert("Xóa lỗi rồi!");
            }
        }
    };

    const handleAddChild = async (e) => {
        if (e.key === 'Enter' || e.type === 'click') {
            if (!childTitle.trim()) return;
            try {
                const finalDeadline = childDeadline && childDeadline.trim() !== "" ? childDeadline : null;
                await nodeService.createNode({ 
                    title: childTitle, 
                    parentId: node.id,
                    weight: childWeight || 1.0,
                    deadline: finalDeadline
                });
                setChildTitle('');
                setChildWeight(1.0);
                setChildDeadline('');
                setShowAddChild(false);
                onDeleteSuccess();
            } catch (err) {
                alert("Thêm task con thất bại!");
            }
        }
    };

    const handleUpdateTitle = async (e) => {
        if (e.key === 'Enter' && editTitle.trim()) {
            try {
                await nodeService.updateNode(node.id, { title: editTitle });
                setIsEditing(false);
                onDeleteSuccess();
            } catch (err) {
                alert("Cập nhật tên thất bại!");
            }
        } else if (e.key === 'Escape') {
            setEditTitle(node.title);
            setIsEditing(false);
        }
    };

    return (
        <div className="ms-4 mb-2" style={{ maxWidth: '750px' }}>
            <div className={`card todo-card shadow-sm ${node.completed ? 'completed' : ''}`}>
                <div className="card-body p-2 d-flex justify-content-between align-items-center">
                    
                    {/* KHỐI BÊN TRÁI: Checkbox + Tên + Deadline */}
                    <div className="d-flex align-items-center flex-grow-1">
                        <input 
                            type="checkbox" 
                            className="form-check-input me-3" 
                            checked={node.completed}
                            onChange={handleToggleComplete}
                            style={{ cursor: 'pointer', width: '20px', height: '20px' }}
                            disabled={node.children && node.children.length > 0}
                        />
                        
                        {isEditing ? (
                            <input 
                                type="text"
                                className="form-control form-control-sm"
                                value={editTitle}
                                onChange={(e) => setEditTitle(e.target.value)}
                                onKeyDown={handleUpdateTitle}
                                onBlur={() => setIsEditing(false)}
                                autoFocus
                            />
                        ) : (
                            <div className="d-flex align-items-center">
                                <span 
                                    className={`h6 mb-0 ${node.completed ? 'text-completed' : ''}`}
                                    onDoubleClick={() => setIsEditing(true)}
                                    style={{ cursor: 'pointer' }}
                                >
                                    {node.title}
                                </span>

                                {node.deadline && (
                                    <small className="text-muted ms-2 border-start ps-2" style={{ fontSize: '0.75rem' }}>
                                        📅 {new Date(node.deadline).toLocaleString('vi-VN')}
                                    </small>
                                )}
                            </div>
                        )}
                    </div>
                    
                    {/* KHỐI BÊN PHẢI: Các nút bấm */}
                    <div className="d-flex align-items-center ms-2">
                        <button className="btn btn-link btn-sm text-warning me-2 p-0 text-decoration-none" onClick={() => setIsEditing(true)}>Sửa</button>
                        <button className="btn btn-link btn-sm text-primary me-2 p-0 text-decoration-none" onClick={() => setShowAddChild(!showAddChild)}>+ Con</button>
                        <button className="btn btn-link btn-sm text-danger p-0 text-decoration-none" onClick={handleDelete}>Xóa</button>
                    </div>
                </div>
            </div>

            {/* Form thêm con (Input đa năng) */}
            {showAddChild && (
                <div className="ms-4 mt-2 p-2 border rounded bg-light d-flex gap-2 align-items-center shadow-sm">
                    <input 
                        type="text" className="form-control form-control-sm" 
                        placeholder="Tên task con..." value={childTitle}
                        onChange={(e) => setChildTitle(e.target.value)}
                        onKeyDown={handleAddChild}
                    />
                    <input 
                        type="number" className="form-control form-control-sm" 
                        style={{ width: '60px' }} placeholder="W" title="Trọng số"
                        value={childWeight} onChange={(e) => setChildWeight(e.target.value)}
                    />
                    <input 
                        type="datetime-local" className="form-control form-control-sm"
                        style={{ width: '160px' }}
                        value={childDeadline} onChange={(e) => setChildDeadline(e.target.value)}
                    />
                    <button className="btn btn-sm btn-primary" onClick={handleAddChild}>Thêm</button>
                </div>
            )}
            
            {/* Đệ quy hiển thị con */}
            {node.children && Array.isArray(node.children) && node.children.length > 0 && (
                <div className="ps-3 mt-1 border-start border-2">
                    {node.children.map(child => (
                        child && <TodoNode key={child.id} node={child} onDeleteSuccess={onDeleteSuccess} />
                    ))}
                </div>
            )}
        </div>
    );
}

export default TodoNode;