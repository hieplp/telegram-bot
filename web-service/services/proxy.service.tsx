import {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import {create, get, getList, update} from "@/shared/utils/api.util";
import ListResp from "@/shared/types/list-resp.t";
import Proxy from "@/shared/types/proxy.t";
import {Option} from "@/shared/layout-components/input/u-select";

const ProxyService = {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  create: async (data: ProxyFomData) => {
    return create("/proxies", data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  bulkCreate: async (data: ProxyFomData[]) => {
    return create("/proxies/bulk", data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  update: async (proxyId: string, data: ProxyFomData) => {
    return update(`/proxies/${proxyId}`, data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getProxy: async (proxyId: string): Promise<Proxy> => {
    return get(`/proxies/${proxyId}`);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getProxies: async (params: {
    pageNo: number,
    pageSize: number
  }): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList("/proxies", params);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  getAllProxies: async (): Promise<Proxy[]> => {
    return get("/proxies/all");
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  toOptions: (data: Proxy[]): Option[] => {
    return data.map((item) => ({
      value: item.proxyId,
      label: `${item.host}:${item.port} (${item.location} : ${item.profileCount})`
    }))
  }

}

export default ProxyService;
