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
  additionalInfo: any;
  botPeer: string;
  botUrl: string;
  botRef: string;
  fileConfigName: string;
}
