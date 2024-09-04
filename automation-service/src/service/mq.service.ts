import {Page} from "puppeteer";
import GameType from "../type/game.type";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";

const MqService = {
    async loginFirstTime(page: Page, game: GameType) {
        // Go to the url with ref link
        await page.goto(game.url);

        // Click one in web button
        await PageService.click(page, SelectorConst.OPEN_IN_WEB);

        // Click launch button
        await PageService.click(page, SelectorConst.CONFIRMATION, 5, 10);

        // Wait for the iframe to load
        await PageService.waitForSelector(page, SelectorConst.IFRAME, 30 * 60);

        const frame = await PageService.getFrame(page, SelectorConst.IFRAME);

        const CREATE_ACCOUNT_SELECTOR = "#root > div > div > div.btn___vwkeu";
        const CONTINUE_SELECTOR = "#root > div > div > div.content___gMlIq > div.btn___JnZi0";

        // Wait for the iframe to load
        await PageService.waitForSelector(frame, CREATE_ACCOUNT_SELECTOR, 60);

        // Click "Create account" button
        await PageService.click(frame, CREATE_ACCOUNT_SELECTOR);

        // Click "Continue" button
        await PageService.click(frame, CONTINUE_SELECTOR);

        // Click "Start" button
        await PageService.click(frame, "#root > div > div > div.content___jvMX0.home___efXf1 > div.btn_claim___AC3ka.farming____9oEZ");
    }
}

export default MqService;