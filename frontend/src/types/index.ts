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

export type EndpointStatus = 'DRAFT' | 'PUBLISHED' | 'STOPPED'

export interface Endpoint {
  id: number
  name: string
  path: string
  description?: string
  status: EndpointStatus
  createdAt?: string
  updatedAt?: string
}

export interface EndpointRequest {
  name: string
  path: string
  description?: string
}

export interface McpToolInfo {
  name: string
  description?: string
}

export interface EndpointTestResult {
  success: boolean
  mcpUrl: string
  errorMessage?: string
  tools: McpToolInfo[]
}
