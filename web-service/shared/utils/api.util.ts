import axios, {AxiosError, type AxiosRequestConfig, type AxiosResponse, type InternalAxiosRequestConfig} from 'axios'
import SuccessCode from "@/shared/constants/SuccessCode";
import ListResp from "@/shared/types/list-resp.t";

const BASE_URL = 'http://localhost:8080'
const WEB_URL = 'http://localhost:3000'

const withCredentials = false

const instance = axios.create({
  baseURL: BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
    'Access-Control-Allow-Origin': WEB_URL
  }
})

const nonAuthInstance = axios.create({
  baseURL: BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
    'Access-Control-Allow-Origin': WEB_URL
  }
})

instance.interceptors.request.use(
  async (config: InternalAxiosRequestConfig<any>) => {
    // Check if access token is available in local storage or store
    // Add access token to headers
    // config.headers.Authorization = getCookie(tokenConstant.accessToken);
    return config
  },
  (error: AxiosError) => {
    return Promise.reject(error)
  }
)

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const handleSuccess = (response: AxiosResponse): any => {
  const data = response.data
  if (SuccessCode.SUCCESS === data.code) {
    return Promise.resolve(data.data)
  }

  return Promise.reject(data.code)
}

const handleError = (error: AxiosError): any => {
  if (error.response) {
    return Promise.reject(error.response.data)
  } else {
    return Promise.reject(error)
  }
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
interface IApiUtil {
  get<T = any>(url: string, config?: AxiosRequestConfig): Promise<T>

  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T>

  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T>

  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<T>
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const ApiUtil: IApiUtil = {
  get: async <T>(url: string, config?: AxiosRequestConfig): Promise<T> => {
    return instance
      .get<T>(url, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  },

  post: async <T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
    return instance
      .post<T>(url, data, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  },

  put: async <T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
    return instance
      .put<T>(url, data, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  },

  delete: async <T>(url: string, config?: AxiosRequestConfig): Promise<T> => {
    return instance
      .delete<T>(url, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  }
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const NonAuthApiUtil: IApiUtil = {
  get: async <T>(url: string, config?: AxiosRequestConfig): Promise<T> => {
    return nonAuthInstance
      .get<T>(url, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  },

  post: async <T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
    return nonAuthInstance
      .post<T>(url, data, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  },

  put: async <T>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
    return nonAuthInstance
      .put<T>(url, data, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  },

  delete: async <T>(url: string, config?: AxiosRequestConfig): Promise<T> => {
    return nonAuthInstance
      .delete<T>(url, {
        ...config,
        withCredentials: withCredentials
      })
      .then(handleSuccess)
      .catch(handleError)
  }
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
export const getList = (url: string, params: any): Promise<ListResp> => {
  return new Promise((resolve, reject) => {
    ApiUtil.get(url, {
      params: params
    })
      .then((data) => {
        resolve(data as ListResp)
      })
      .catch((error) => {
        reject(error)
      })
  })
}

export const get = (url: string): Promise<any> => {
  return new Promise((resolve, reject) => {
    ApiUtil.get(url)
      .then((data) => {
        resolve(data)
      })
      .catch((error) => {
        reject(error)
      })
  })
}

export const create = (url: string, data: any): Promise<any> => {
  return new Promise((resolve, reject) => {
    ApiUtil.post(url, data)
      .then((data) => {
        resolve(data)
      })
      .catch((error) => {
        reject(error)
      })
  })
}

export const update = (url: string, data: any): Promise<any> => {
  return new Promise((resolve, reject) => {
    ApiUtil.put(url, data)
      .then((data) => {
        resolve(data)
      })
      .catch((error) => {
        reject(error)
      })
  })
}

export {ApiUtil, NonAuthApiUtil}
