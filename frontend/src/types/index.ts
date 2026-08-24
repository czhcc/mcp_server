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

export type ToolStatus = 'DRAFT' | 'PUBLISHED' | 'UPDATED'

export type ToolParamType = 'string' | 'number' | 'boolean' | 'object' | 'array'

export interface ToolParam {
  id?: number
  name: string
  description?: string
  dataType: ToolParamType
  required: boolean
  sortOrder: number
}

export interface ToolVersionInfo {
  id: number
  versionNumber: number
  scriptContent: string
  createdAt: string
  params: ToolParam[]
}

export interface Tool {
  id: number
  endpointId: number
  name: string
  description: string
  status: ToolStatus
  publishedVersionId?: number | null
  createdAt?: string
  updatedAt?: string
  versions: ToolVersionInfo[]
  latestVersion?: ToolVersionInfo
}

export interface ToolRequest {
  name: string
  description: string
  scriptContent: string
  params: ToolParam[]
}

export interface ToolTestResult {
  success: boolean
  code?: string
  message?: string
  data?: unknown
  warnings?: string[]
  stdout?: string
  errorMessage?: string
  executedScript?: string
}

export interface ToolCallLog {
  id: number
  endpointId?: number
  endpointName?: string
  endpointPath?: string
  toolId?: number
  toolName: string
  inputArguments?: string
  metaContent?: string
  resultCode?: string
  resultMessage?: string
  resultData?: string
  success: boolean
  durationMs?: number
  errorMessage?: string
  createdAt: string
}

export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface ToolCallLogQuery {
  endpointId?: number | null
  toolName?: string
  success?: boolean | null
  startTime?: string
  endTime?: string
  page: number
  size: number
}

export interface ApiKeyEndpointInfo {
  id: number
  name: string
  path: string
}

export interface ApiKey {
  id: number
  name: string
  description?: string
  apiKey: string
  enabled: boolean
  expiresAt?: string | null
  createdAt?: string
  updatedAt?: string
  endpoints: ApiKeyEndpointInfo[]
}

export interface ApiKeyCreateRequest {
  name: string
  description?: string
  endpointIds: number[]
}

export interface ApiKeyUpdateRequest {
  name?: string
  description?: string
  enabled?: boolean
  expiresAt?: string | null
}

export interface DataSource {
  id: number
  name: string
  description?: string
  host: string
  port: number
  databaseName: string
  username: string
  password: string
  jdbcParams?: string
  driverPath?: string
  createdAt?: string
  updatedAt?: string
}

export interface DataSourceRequest {
  name: string
  description?: string
  host: string
  port: number
  databaseName: string
  username: string
  password: string
  jdbcParams?: string
  driverPath?: string
}

export interface DataSourceTestResult {
  success: boolean
  message: string
}

export interface SqlExecutionResult {
  success: boolean
  hasResultSet: boolean
  columns?: string[]
  rows?: unknown[][]
  affectedRows?: number
  durationMs?: number
  errorMessage?: string
}
