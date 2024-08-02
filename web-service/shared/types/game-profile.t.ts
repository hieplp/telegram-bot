import Game from "@/shared/types/game.t";
import Profile from "@/shared/types/profile.t";

export default interface GameProfile {
  game: Game;
  profile: Profile;
  queryId: string;
  status?: string;
  createdAt?: Date;
  lastModifiedAt?: Date;
}
