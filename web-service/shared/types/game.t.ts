export default interface Game {
  gameId: string;
  name: string;
  type: string;
  description: string;
  refLink: string;
  durationInSecs: number;
  createdAt: string;
  updatedAt: string;
  additionalData: any;
}
