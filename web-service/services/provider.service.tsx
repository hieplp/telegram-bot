import ListResp from "@/shared/types/list-resp.t";
import {create, getList} from "@/shared/utils/api.util";
import {ProviderFomData} from "@/pages/provider/create/_components/CreateForm";

const ProviderService = {
  create: async (data: ProviderFomData) => {
    return create("/providers", data);
  },

  getProviders: async (params: {
    pageNo: number,
    pageSize: number
  }): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList("/providers", params);
  }
}

export default ProviderService;
