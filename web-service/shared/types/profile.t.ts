import Proxy from "@/shared/types/proxy.t";
import Shop from "@/shared/types/shop.t";
import Group from "@/shared/types/group.t";

export default interface Profile {
  profileId?: string;
  phoneNumber: string;
  description?: string;
  location?: string;
  type: string;
  status?: string;
  proxy?: Proxy;
  shop?: Shop;
  group?: Group;
  createdAt?: Date;
  updatedAt?: string;
  fa2Code?: string;
}
