export interface User {
  id: number
  username: string
  nickname?: string
  email?: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  username: string
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  timestamp: string
}
