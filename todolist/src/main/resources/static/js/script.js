// ===================================
// To-Do List App - Client-side Logic
// Communicates with backend REST API using fetch()
// ===================================

// Base API endpoint
const API_URL = '/api/tasks';

// DOM Elements
const taskList = document.getElementById('taskList');
const taskTitleInput = document.getElementById('taskTitle');
const taskDescriptionInput = document.getElementById('taskDescription');
const addTaskBtn = document.getElementById('addTaskBtn');
const emptyState = document.getElementById('emptyState');
const totalCountEl = document.getElementById('totalCount');
const pendingCountEl = document.getElementById('pendingCount');
const completedCountEl = document.getElementById('completedCount');
const filterButtons = document.querySelectorAll('.filter-btn');

// Edit modal elements
const editModal = document.getElementById('editModal');
const editTaskTitle = document.getElementById('editTaskTitle');
const editTaskDescription = document.getElementById('editTaskDescription');
const saveEditBtn = document.getElementById('saveEditBtn');
const cancelEditBtn = document.getElementById('cancelEditBtn');

let currentEditId = null;   // Tracks which task is being edited
let currentFilter = 'all';  // Tracks active filter

// ===================================
// Add New Task
// ===================================
addTaskBtn.addEventListener('click', async () => {
    const title = taskTitleInput.value.trim();
    const description = taskDescriptionInput.value.trim();

    if (!title) {
        alert('Please enter a task title.');
        return;
    }

    try {
        const response = await fetch(API_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title, description, completed: false })
        });

        if (!response.ok) throw new Error('Failed to add task');

        taskTitleInput.value = '';
        taskDescriptionInput.value = '';

        window.location.reload(); // Simple refresh to re-render list from server
    } catch (error) {
        console.error(error);
        alert('Error adding task. Please try again.');
    }
});

// Allow pressing Enter to add task
taskTitleInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') addTaskBtn.click();
});

// ===================================
// Toggle Task Completion
// ===================================
taskList.addEventListener('click', async (e) => {
    if (e.target.classList.contains('task-checkbox')) {
        const taskItem = e.target.closest('.task-item');
        const taskId = taskItem.getAttribute('data-id');

        try {
            const response = await fetch(`${API_URL}/${taskId}/toggle`, {
                method: 'PATCH'
            });

            if (!response.ok) throw new Error('Failed to update task');

            window.location.reload();
        } catch (error) {
            console.error(error);
            alert('Error updating task status.');
        }
    }

    // Delete Task
    if (e.target.classList.contains('btn-delete')) {
        const taskItem = e.target.closest('.task-item');
        const taskId = taskItem.getAttribute('data-id');

        if (confirm('Are you sure you want to delete this task?')) {
            try {
                const response = await fetch(`${API_URL}/${taskId}`, {
                    method: 'DELETE'
                });

                if (!response.ok) throw new Error('Failed to delete task');

                taskItem.remove();
                updateEmptyState();
            } catch (error) {
                console.error(error);
                alert('Error deleting task.');
            }
        }
    }

    // Open Edit Modal
    if (e.target.classList.contains('btn-edit')) {
        const taskItem = e.target.closest('.task-item');
        currentEditId = taskItem.getAttribute('data-id');

        const title = taskItem.querySelector('.task-title').textContent;
        const description = taskItem.querySelector('.task-description').textContent;

        editTaskTitle.value = title;
        editTaskDescription.value = description;

        editModal.classList.add('active');
    }
});

// ===================================
// Save Edited Task
// ===================================
saveEditBtn.addEventListener('click', async () => {
    const title = editTaskTitle.value.trim();
    const description = editTaskDescription.value.trim();

    if (!title) {
        alert('Task title cannot be empty.');
        return;
    }

    try {
        const response = await fetch(`${API_URL}/${currentEditId}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title, description })
        });

        if (!response.ok) throw new Error('Failed to update task');

        editModal.classList.remove('active');
        window.location.reload();
    } catch (error) {
        console.error(error);
        alert('Error saving task.');
    }
});

// Close modal on cancel
cancelEditBtn.addEventListener('click', () => {
    editModal.classList.remove('active');
    currentEditId = null;
});

// Close modal when clicking outside the box
editModal.addEventListener('click', (e) => {
    if (e.target === editModal) {
        editModal.classList.remove('active');
    }
});

// ===================================
// Filtering Tasks (All / Pending / Completed)
// ===================================
filterButtons.forEach(btn => {
    btn.addEventListener('click', () => {
        filterButtons.forEach(b => b.classList.remove('active'));
        btn.classList.add('active');

        currentFilter = btn.getAttribute('data-filter');
        applyFilter();
    });
});

function applyFilter() {
    const tasks = document.querySelectorAll('.task-item');

    tasks.forEach(task => {
        const isCompleted = task.getAttribute('data-completed') === 'true';

        switch (currentFilter) {
            case 'pending':
                task.style.display = isCompleted ? 'none' : 'flex';
                break;
            case 'completed':
                task.style.display = isCompleted ? 'flex' : 'none';
                break;
            default:
                task.style.display = 'flex';
        }
    });
}

// ===================================
// Update Empty State Visibility
// ===================================
function updateEmptyState() {
    const remainingTasks = document.querySelectorAll('.task-item').length;
    emptyState.style.display = remainingTasks === 0 ? 'block' : 'none';
}