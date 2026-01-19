export function getCurrentUser() {
  if (typeof window === 'undefined') return null
  const raw = window.localStorage.getItem('user')
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch (e) {
    return null
  }
}

export function setCurrentUser(user) {
  if (typeof window === 'undefined') return
  window.localStorage.setItem('user', JSON.stringify(user))
}

export function clearCurrentUser() {
  if (typeof window === 'undefined') return
  window.localStorage.removeItem('user')
}




