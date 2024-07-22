import Shop from "@/shared/types/shop.t";
import Profile from "@/shared/types/profile.t";

export default interface Proxy {
  proxyId: string,
  host: string,
  port: number,
  username: string,
  password: string,
  type: string,
  status: string,
  createdAt: Date,
  updatedAt?: Date,
  expiredAt?: Date,
  profileCount: number,
  profiles?: Profile[],
  shop?: Shop,
  location: string,
}
