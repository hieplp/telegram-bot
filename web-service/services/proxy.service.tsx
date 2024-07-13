import {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import {ApiUtil} from "@/shared/utils/api.util";
import ListResp from "@/shared/types/list-resp.t";

const ProxyService = {
  create: async (data: ProxyFomData) => {
    return new Promise((resolve, reject) => {
      ApiUtil.post("/proxies", data)
        .then((data) => {
          resolve(data)
        })
        .catch((error) => {
          reject(error)
        })
    })
  },

  bulkCreate: async (data: ProxyFomData[]) => {
    return new Promise((resolve, reject) => {
      ApiUtil.post("/proxies/bulk", data)
        .then((data) => {
          resolve(data)
        })
        .catch((error) => {
          reject(error)
        })
    })
  },

  getProxies: async (params: {
    pageNo: number,
    pageSize: number
  }): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return new Promise((resolve, reject) => {
      ApiUtil.get("/proxies", {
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
}

export default ProxyService;
