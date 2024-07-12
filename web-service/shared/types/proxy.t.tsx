export default interface Proxy {
  proxyId: string,
  host: string,
  port: number,
  username: string,
  password: string,
  type: string,
  status: string,
  createdAt: Date,
  updatedAt?: Date,
  expiredAt?: Date,
  profileCount: number
}
