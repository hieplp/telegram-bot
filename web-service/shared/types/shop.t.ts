import Provider from "@/shared/types/provider.t";

export default interface Shop {
  shopId: string;
  name: string;
  description: string;
  link: string;
  status: string;
  createdAt: Date;
  provider?: Provider;
}
