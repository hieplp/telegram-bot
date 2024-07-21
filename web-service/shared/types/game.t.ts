export default interface Game {
  gameId: string;
  name: string;
  type: string;
  status: string;
  description: string;
  refLink: string;
  durationInSecs: number;
  createdAt: Date;
  updatedAt: Date;
  additionalData: any;
}
