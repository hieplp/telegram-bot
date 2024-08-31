import {Page} from "puppeteer";
import Strings from "../util/strings";
import logger from "../util/logger";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";
import ThreadUtil from "../util/thread";
import GameType from "../type/game.type";

const TelegramService = {

    getFrameSrc: async (
        page: Page,
        game: GameType,
    ): Promise<string> => {
        // Go to the url
        await PageService.goto(page, game.url);

        // Check if there is a start button, click it
        await PageService.clickEvaluate(page, game.startBtn);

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
    }
};

export default TelegramService;