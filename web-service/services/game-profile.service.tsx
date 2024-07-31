import ListResp from "@/shared/types/list-resp.t";
import {create, get, getList} from "@/shared/utils/api.util";
import SearchParams from "@/pages/game/[gameId]/profile/_type/search-params";

export type GetGameProfilesParams = {
  pageNo: number;
  pageSize: number;
} & SearchParams

export type SaveGameProfileReq = {
  profileId?: string;
  queryId: string;
}

export type GameProfileStatisticRes = {
  total: number;
  active: number;
  inactive: number;
}

const GameProfileService = {

  saveProfiles: async (gameId: string, reqs: SaveGameProfileReq[]) => {
    return create(`/games/${gameId}/profiles/all`, reqs);
  },

  saveProfile: async (gameId: string, req: SaveGameProfileReq) => {
    return create(`/games/${gameId}/profiles`, req);
  },

  getProfiles: async (gameId: string, params: GetGameProfilesParams): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList(`/games/${gameId}/profiles`, params);
  },

  getStatistics: async (gameId: string): Promise<GameProfileStatisticRes> => {
    return get(`/games/${gameId}/profiles/statistics`);
  },

  getConfig: async (gameId: string) => {
    return get(`/games/${gameId}/profiles/config`);
  },

  saveTData: async (gameId: string, profileId?: string) => {
    return get(`/games/${gameId}/profiles/${profileId}/telegram-data`);
  }

}

export default GameProfileService;
