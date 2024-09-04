import {Page} from "puppeteer";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";
import GameType from "../type/game.type";
import ThreadUtil from "../util/thread";
import logger from "../util/logger";

const BlumService = {
    async loginFirstTime(page: Page, game: GameType) {
        // Go to the url with ref link
        await PageService.goto(page, game.url);

        // Click one in web button
        await PageService.click(page, SelectorConst.OPEN_IN_WEB);

        // Click launch button
        await PageService.click(page, SelectorConst.CONFIRMATION);

        // Wait for the iframe to load
        await PageService.waitForSelector(page, SelectorConst.IFRAME, 30 * 60);

        // Get the iframe
        const frame = await PageService.getFrame(page, SelectorConst.IFRAME);

        // Click "Continue" button
        await PageService.click(
            frame,
            "#app > div.daily-reward-page.page.no-padding > div > div.pages-daily-reward-reward > div.footer > div.kit-fixed-wrapper.no-layout-tabs > button",
            5, 60
        );

        // Click "Claim" button
        await PageService.click(
            frame,
            "#app > div.index-page.page > div > div.kit-fixed-wrapper.has-layout-tabs > div > button"
        )
    }
};

export default BlumService;