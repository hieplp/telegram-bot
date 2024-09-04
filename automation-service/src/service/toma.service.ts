import {Page} from "puppeteer";
import GameType from "../type/game.type";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";

const TomaService = {
    async loginFirstTime(page: Page, game: GameType) {
        // Go to the url with ref link
        await PageService.goto(page, game.url);

        // Click one in web button
        await PageService.click(page, SelectorConst.OPEN_IN_WEB);

        // Click confirm button
        await PageService.click(page, SelectorConst.CONFIRMATION);

        // Wait for the iframe to load
        await PageService.waitForSelector(page, SelectorConst.IFRAME, 30 * 60);

        // Get the iframe
        const frame = await PageService.getFrame(page, SelectorConst.IFRAME);

        // Click "Start earning $TOMATO" button
        await PageService.click(frame, "#root > div > div > div._btnWrap_1w1k2_52");

        // Click "View My Level" button
        await PageService.click(frame, "#root > div > div > div._cta_1fdzd_52");
    }
};

export default TomaService;