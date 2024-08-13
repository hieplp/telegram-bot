import {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import {create, get, getList, update} from "@/shared/utils/api.util";
import ListResp from "@/shared/types/list-resp.t";
import Proxy from "@/shared/types/proxy.t";
import {Option} from "@/shared/layout-components/input/u-select";
import ReplaceProxyData from "@/pages/proxy/replace/_types/ReplaceProxyData";

export type ProxyStatisticRes = {
  total: number,
  active: number,
  inactive: number,
  expired: number,
  soonExpired: number
}

const ProxyService = {

  create: async (data: ProxyFomData) => {
    return create("/proxies", data);
  },

  bulkCreate: async (data: ProxyFomData[]) => {
    return create("/proxies/bulk", data);
  },

  update: async (proxyId: string, data: ProxyFomData) => {
    return update(`/proxies/${proxyId}`, data);
  },

  getProxy: async (proxyId: string): Promise<Proxy> => {
    return get(`/proxies/${proxyId}`);
  },

  getProxies: async (params: {
    pageNo: number,
    pageSize: number
  }): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList("/proxies", params);
  },

  getAllProxies: async (): Promise<Proxy[]> => {
    return get("/proxies/all");
  },

  getStatistic: async (): Promise<ProxyStatisticRes> => {
    return get("/proxies/statistic");
  },

  toOptions: (data: Proxy[]): Option[] => {
    return data.map((item) => ({
      value: item.proxyId,
      label: `${item.host}:${item.port} (${item.location} : ${item.profileCount})`
    }))
  },

  replace: (data: ReplaceProxyData[]) => {
    return create("/proxies/replace", data);
  }

}

export default ProxyService;
