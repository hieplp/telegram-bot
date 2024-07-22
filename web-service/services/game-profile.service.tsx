import ListResp from "@/shared/types/list-resp.t";
import {create, getList} from "@/shared/utils/api.util";
import SearchParams from "@/pages/game/[gameId]/profile/_type/search-params";

export type GetGameProfilesParams = {
  pageNo: number;
  pageSize: number;
} & SearchParams

export type SaveGameProfileReq = {
  profileId?: string;
  queryId: string;
}

const GameProfileService = {
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  saveProfiles: async (gameId: string, reqs: SaveGameProfileReq[]) => {
    return create(`/games/${gameId}/profiles/all`, reqs);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  saveProfile: async (gameId: string, req: SaveGameProfileReq) => {
    return create(`/games/${gameId}/profiles`, req);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getProfiles: async (gameId: string, params: GetGameProfilesParams): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList(`/games/${gameId}/profiles`, params);
  }

}

export default GameProfileService;
