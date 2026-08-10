import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useEndpointStore } from '@/stores/endpoint'
import request from '@/utils/request'

vi.mock('@/utils/request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
}))

describe('Endpoint Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('should fetch all endpoints', async () => {
    const mockEndpoints = [
      { id: 1, name: '搜索', path: '/mcp/search', description: '搜索工具', status: 'DRAFT' },
    ]
    vi.mocked(request.get).mockResolvedValue({
      data: { code: 200, data: mockEndpoints },
    })

    const store = useEndpointStore()
    await store.fetchAll()

    expect(store.endpoints).toHaveLength(1)
    expect(store.endpoints[0].path).toBe('/mcp/search')
  })

  it('should create endpoint', async () => {
    vi.mocked(request.post).mockResolvedValue({
      data: { code: 200, data: { id: 1, name: '搜索', path: '/mcp/search', status: 'DRAFT' } },
    })
    vi.mocked(request.get).mockResolvedValue({
      data: { code: 200, data: [{ id: 1, name: '搜索', path: '/mcp/search', status: 'DRAFT' }] },
    })

    const store = useEndpointStore()
    const result = await store.create({ name: '搜索', path: '/mcp/search' })

    expect(result).toBe(true)
    expect(store.endpoints).toHaveLength(1)
  })

  it('should publish endpoint', async () => {
    vi.mocked(request.post).mockResolvedValue({
      data: { code: 200, data: { id: 1, name: '搜索', path: '/mcp/search', status: 'PUBLISHED' } },
    })
    vi.mocked(request.get).mockResolvedValue({
      data: { code: 200, data: [{ id: 1, name: '搜索', path: '/mcp/search', status: 'PUBLISHED' }] },
    })

    const store = useEndpointStore()
    const result = await store.publish(1)

    expect(result).toBe(true)
    expect(store.endpoints[0].status).toBe('PUBLISHED')
  })

  it('should stop endpoint', async () => {
    vi.mocked(request.post).mockResolvedValue({
      data: { code: 200, data: { id: 1, name: '搜索', path: '/mcp/search', status: 'STOPPED' } },
    })
    vi.mocked(request.get).mockResolvedValue({
      data: { code: 200, data: [{ id: 1, name: '搜索', path: '/mcp/search', status: 'STOPPED' }] },
    })

    const store = useEndpointStore()
    const result = await store.stop(1)

    expect(result).toBe(true)
    expect(store.endpoints[0].status).toBe('STOPPED')
  })

  it('should handle publish failure', async () => {
    vi.mocked(request.post).mockResolvedValue({
      data: { code: 2002, message: '端点已发布' },
    })

    const store = useEndpointStore()
    const result = await store.publish(1)

    expect(result).toBe(false)
    expect(store.error).toBe('端点已发布')
  })
})
