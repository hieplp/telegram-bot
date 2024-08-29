export default interface ProfileType {
    profileId: string;
    browserLocation?: string;
    remoteDebuggingAddress: string;
    driverPath?: string;
    processId?: number;
}