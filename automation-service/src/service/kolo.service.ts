import {Page} from "puppeteer";
import GameType from "../type/game.type";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";
import logger from "../util/logger";
import ThreadUtil from "../util/thread";

const KoloService = {
    async loginFirstTime(page: Page, game: GameType) {
        // Go to the url with ref link
        await PageService.goto(page, game.url);

        // Click one in web button
        await PageService.click(page, SelectorConst.OPEN_IN_WEB);

        // Click start button
        await PageService.clickEvaluate(page, SelectorConst.START_BTN);

        await ThreadUtil.sleep(15)

        // Click launch button
        // await PageService.click(page, SelectorConst.CONFIRMATION);

        // Click launch button if exists
        await PageService.click(page, "#column-center > div > div > div.chat-input.chat-input-main > div > div.rows-wrapper-wrapper > div > div.new-message-wrapper.rows-wrapper-row.has-offset > div.new-message-bot-commands.is-view");

        // Click launch button
        await PageService.click(page, SelectorConst.CONFIRMATION);

        // Wait for the iframe to load
        await PageService.waitForSelector(page, SelectorConst.IFRAME, 30 * 60);

        //
        const frame = await PageService.getFrame(page, SelectorConst.IFRAME);

        // Wait for the iframe to load
        await PageService.waitForSelector(
            frame,
            "#app > div > div > div.screen-primary__footer.pt-4 > button",
            30
        );

        // Click "Continue" button
        await PageService.click(frame, "#app > div > div > div.screen-primary__footer.pt-4 > button",);

    }
}

export default KoloService;