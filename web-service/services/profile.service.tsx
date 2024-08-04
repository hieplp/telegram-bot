import {create, get, getList, update} from "@/shared/utils/api.util";
import {ProfileFormData} from "@/pages/profile/create/_components/CreateForm";
import ListResp from "@/shared/types/list-resp.t";
import Profile from "@/shared/types/profile.t";
import {Option} from "@/shared/layout-components/input/u-select";

export type GetProfilesParams = {
  pageNo: number,
  pageSize: number,
  proxyId?: string,
  groupId?: string,
  phoneNumber?: string,
}

const ProfileService = {
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  create: async (data: ProfileFormData) => {
    return create("/profiles", data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  bulkCreate: async (data: ProfileFormData[]) => {
    return create("/profiles/bulk", data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  update: async (profileId: string, data: ProfileFormData) => {
    return update(`/profiles/${profileId}`, data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getProfile: async (profileId: string): Promise<Profile> => {
    return get(`/profiles/${profileId}`);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getProfiles: async (params: GetProfilesParams): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList("/profiles", params);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getAllProfiles: async (): Promise<Profile[]> => {
    return get("/profiles/all");
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  toOptions: (data: Profile[]): Option[] => {
    return data.map((item) => ({
      value: item.profileId ?? "",
      label: item.phoneNumber
    }))
  }

}

export default ProfileService;
