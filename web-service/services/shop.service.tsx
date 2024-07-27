import {ShopFomData} from "@/pages/shop/create/_components/CreateForm";
import {create, get, getList, update} from "@/shared/utils/api.util";
import {Option} from "@/shared/layout-components/input/u-select";
import Shop from "@/shared/types/shop.t";

export type GetShopsParams = {
  pageNo: number,
  pageSize: number,
  providerId?: string,
}

const ShopService = {

  create: async (data: ShopFomData) => {
    return create('/shops', data)
  },

  update: async (shopId: string, data: ShopFomData) => {
    return update(`/shops/${shopId}`, data)
  },

  getShop: async (shopId: string): Promise<Shop> => {
    return get(`/shops/${shopId}`)
  },

  getShops: async (params: GetShopsParams) => {
    params.pageNo = params.pageNo - 1
    return getList('/shops', params)
  },

  getAllShops: async (): Promise<Shop[]> => {
    return get('/shops/all')
  },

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
