import {GroupFormData} from "@/pages/profile-group/create/_components/CreateForm";
import {create, get, getList} from "@/shared/utils/api.util";
import ListResp from "@/shared/types/list-resp.t";
import Group from "@/shared/types/group.t";
import {Option} from "@/shared/layout-components/input/u-select";

const GroupService = {
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  create: async (data: GroupFormData) => {
    return create("/groups", data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getGroups: async (params: {
    pageNo: number,
    pageSize: number
  }): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList("/groups", params);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getAllGroups: async (): Promise<Group[]> => {
    return get("/groups/all");
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  toOptions: (groups: Group[]): Option[] => {
    const options = [] as Option[];
    groups.forEach((group) => {
      options.push({
        value: group.groupId,
        label: group.name
      });
    });

    return options;
  }
}

export default GroupService;
