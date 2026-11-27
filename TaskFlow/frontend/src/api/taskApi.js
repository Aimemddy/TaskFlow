import axios from 'axios'

const api = axios.create({
  baseURL: '/api/',
  timeout: 5000
})

export function getTasks(status = 'all') {
  return api.get('tasks', { params: { status } })
}

export function getTaskById(id) {
  return api.get(`tasks/${id}`)
}

export function createTask(title) {
  return api.post('tasks', { title })
}

export function updateStatus(id, completed) {
  return api.patch(`tasks/${id}/status`, { completed })
}

export function updateNote(id, note) {
  return api.patch(`tasks/${id}/note`, { note })
}

export function updateTitle(id, title) {
  return api.put(`tasks/${id}`, { title })
}

export function deleteTask(id) {
  return api.delete(`tasks/${id}`)
}