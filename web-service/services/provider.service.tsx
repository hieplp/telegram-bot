import ListResp from "@/shared/types/list-resp.t";
import {create, get, getList} from "@/shared/utils/api.util";
import {ProviderFomData} from "@/pages/provider/create/_components/CreateForm";
import Provider from "@/shared/types/provider.t";
import {Option} from "@/shared/layout-components/input/u-select";

const ProviderService = {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  create: async (data: ProviderFomData) => {
    return create("/providers", data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getProviders: async (params: {
    pageNo: number,
    pageSize: number
  }): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList("/providers", params);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getAllProviders: async (): Promise<Provider[]> => {
    return get("/providers/all");
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  toOptions: (providers: Provider[]): Option[] => {
    const options = [] as Option[];
    providers.forEach((provider) => {
      options.push({
        value: provider.providerId,
        label: provider.name
      });
    });
    return options;
  }
}

export default ProviderService;
