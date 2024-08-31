import ApiConst from "../constant/ApiConst";
import logger from "../util/logger";
import BrowserType from "../type/browser.type";
import ProfileType from "../type/profile.type";

const GpmService = {
    getProfiles: () => {
        fetch("http://127.0.0.1:19995/api/v3/profiles")
            .then(response => response.json())
            .then(data => {
                console.log(data);
            });
    },

    getProfile: (profileId: string) => {
        return new Promise((resolve, reject) => {
            fetch(`${ApiConst.HOST}/profiles/${profileId}`)
                .then(response => response.json())
                .then(res => {
                    logger.debug(`Get profile: ${profileId} response: ${JSON.stringify(res)}`);
                    const {data} = res;
                    resolve(data);
                })
                .catch(err => reject(err));
        });
    },

    openProfile: (profileId: string): Promise<ProfileType> => {
        return new Promise((resolve, reject) => {
            fetch(`${ApiConst.HOST}/profiles/start/${profileId}`, {
                method: "POST",
            })
                .then(response => response.json())
                .then(res => {
                    logger.debug(`Open profile: ${profileId} response: ${JSON.stringify(res)}`);
                    const {data} = res;
                    resolve({
                        profileId: data["profile_id"],
                        browserLocation: data["browser_location"],
                        remoteDebuggingAddress: data["remote_debugging_address"],
                        driverPath: data["driver_path"],
                        processId: data["process_id"],
                    });
                })
                .catch(err => reject(err));
        });
    },

    closeProfile: (profileId: string): Promise<void> => {
        return new Promise((resolve, reject) => {
            fetch(`${ApiConst.HOST}/profiles/close/${profileId}`)
                .then(response => response.json())
                .then(res => {
                    logger.debug(`Close profile: ${profileId} response: ${JSON.stringify(res)}`);
                    resolve();
                })
                .catch(err => reject(err));
        });
    },

    getBrowser: (debugAddress: string): Promise<BrowserType> => {
        return new Promise((resolve, reject) => {
            fetch(`http://${debugAddress}/json/version`)
                .then(response => response.json())
                .then(res => {
                    logger.debug(`Get browser: ${debugAddress} response: ${JSON.stringify(res)}`);
                    resolve({
                        webSocketDebuggerUrl: res["webSocketDebuggerUrl"],
                    });
                })
                .catch(err => {
                    console.log(err);
                    reject(err)
                });
        });
    }

}

export default GpmService;