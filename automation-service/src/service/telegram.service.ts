import puppeteer, {Page} from "puppeteer";
import Strings from "../util/strings";
import logger from "../util/logger";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";
import ThreadUtil from "../util/thread";
import GameType from "../type/game.type";
import GpmService from "./gpm.service";
import fs from "fs";

const TelegramService = {

    getFrameSrc: async (
        page: Page,
        game: GameType,
    ): Promise<string> => {
        // Go to the url
        await PageService.goto(page, game.url);

        // await page.reload();

        // Check if there is a start button, click it
        switch (game.startBtnType) {
            case "class":
                console.log("class", game.startBtn, game.name);
                await PageService.clickEvaluateClass(page, game.startBtn);
                break;
            case "selector":
            default:
                await PageService.clickEvaluate(page, game.startBtn);
                break;
        }

        // Check if there is a confirmation, click it
        await PageService.click(page, SelectorConst.CONFIRMATION);

        // Wait for the iframe to load
        await ThreadUtil.sleep(5);
        await page.waitForSelector(SelectorConst.IFRAME);

        //  Get iframe source
        const iframe = await page.$eval(SelectorConst.IFRAME, (e: any) => e.src);
        logger.info(`IFrame: ${iframe}`);

        // Close the iframe
        await PageService.clickEvaluateClass(page, SelectorConst.CLOSE_BTN);

        return iframe;
    },

    getQueryId: (frameSrc: string): string => {
        const uri = decodeURI(Strings.substring(frameSrc, "tgWebAppData=", "&tgWebAppVersion="));
        return uri.replace(/%3D/g, "=");
    },

    processProfile: async (profileId: string, games: GameType[]): Promise<void> => {
        const processProfileInternal = async (profileId: string) => {
            logger.info(`Processing profile: ${profileId}`);

            // Open profile
            const profile = await GpmService.openProfile(profileId);

            // wait for the browser to open
            await ThreadUtil.sleep(5);

            // Get the browser information
            const gpmBrowser = await GpmService.getBrowser(profile.remoteDebuggingAddress);

            // Connect to the browser
            const browser = await puppeteer.connect({
                browserWSEndpoint: gpmBrowser.webSocketDebuggerUrl,
            });

            // let page = await browser.newPage();
            let page: Page | null = null;
            for (const game of games) {

                // Close old page
                if (page) {
                    await page.close();
                    await ThreadUtil.sleep(5);
                }

                // Open a new page
                page = await browser.newPage();

                // Close other pages except opened page
                // await PageService.closeOtherTabs(page);

                // Get the iframe source
                const iframe = await TelegramService.getFrameSrc(page, game,);

                // Get the query id
                const queryId = TelegramService.getQueryId(iframe);
                logger.info(`${game.name} - queryId: ${queryId}`);

                // Append the query id to file
                fs.appendFileSync(game.file, profileId + "," + queryId + "\n");

                // Wait for next game
                await ThreadUtil.sleep(5);
            }

            // Close the browser
            await GpmService.closeProfile(profileId);

        };

        return new Promise<void>(async (resolve, reject) => {
            try {
                await processProfileInternal(profileId);
                logger.info(`Processed profile: ${profileId}`);
                resolve();
            } catch (e) {
                logger.error(`Error processing profile: ${profileId}: ${e}`);
                reject(e);
            }
        });
    }

};

export default TelegramService;