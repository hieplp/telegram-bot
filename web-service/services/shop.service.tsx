import {ShopFomData} from "@/pages/shop/create/_components/CreateForm";
import {create, get, getList} from "@/shared/utils/api.util";
import {Option} from "@/shared/layout-components/input/u-select";
import Shop from "@/shared/types/shop.t";

const ShopService = {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  create: async (data: ShopFomData) => {
    return create('/shops', data)
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getShops: async (params: {
    pageNo: number,
    pageSize: number,
  }) => {
    params.pageNo = params.pageNo - 1
    return getList('/shops', params)
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getAllShops: async (): Promise<Shop[]> => {
    return get('/shops/all')
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  toOptions: (shops: Shop[]): Option[] => {
    const options = [] as Option[]
    shops.forEach((shop) => {
      options.push({
        value: shop.shopId,
        label: shop.name,
      })
    })
    return options;
  }
}

export default ShopService
