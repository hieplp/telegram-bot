import {create, get, getList, update} from "@/shared/utils/api.util";
import {GameFormData} from "@/pages/game/create/_components/CreateForm";
import ListResp from "@/shared/types/list-resp.t";
import Game from "@/shared/types/game.t";
import SearchParams from "@/pages/game/list/_type/search-params";

export type GetGamesParams = {
  pageNo: number;
  pageSize: number;
} & SearchParams

const GameService = {
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  create: async (data: GameFormData) => {
    return create("/games", data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  update: async (gameId: string, data: GameFormData) => {
    return update(`/games/${gameId}`, data);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getGame: async (gameId: string): Promise<Game> => {
    return get(`/games/${gameId}`);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getGames: async (params: GetGamesParams): Promise<ListResp> => {
    params.pageNo = params.pageNo - 1;
    return getList("/games", params);
  },

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  getAllGames: async (): Promise<Game[]> => {
    return get("/games/all");
  }

}

export default GameService;
