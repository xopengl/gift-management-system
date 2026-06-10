// API类型声明文件

// 扩展ImportMeta
interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string
  readonly BASE_URL: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

// 扩展AxiosResponse
declare module 'axios' {
  interface AxiosResponse<T = any> {
    data: T
    status: number
    statusText: string
    headers: any
    config: any
    request?: any
  }
}

// Element Plus locale
declare module 'element-plus/dist/locale/zh-cn' {
  const locale: any
  export default locale
}
