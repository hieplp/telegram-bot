import {Page} from "puppeteer";
import GameType from "../type/game.type";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";
import logger from "../util/logger";


const TimeFarmService = {
    async loginFirstTime(page: Page, game: GameType) {
        // Go to the url with ref link
        await PageService.goto(page, game.url);

        // Click one in web button
        await PageService.click(page, SelectorConst.OPEN_IN_WEB);

        // Click start button
        const START_BTN = "#column-center > div > div > div.chat-input.chat-input-main > div > div.chat-input-control.chat-input-wrapper > button:nth-child(1)";
        await PageService.clickEvaluate(page, START_BTN);

        // Click launch button
        const LAUNCH_BTN = "is-web-view reply-markup-button rp";
        await PageService.clickEvaluateClass(page, LAUNCH_BTN);

        // Click confirm button
        await PageService.click(page, SelectorConst.CONFIRMATION);

        // Wait for the iframe to load
        await PageService.waitForSelector(page, SelectorConst.IFRAME, 30 * 60);

        // Get the iframe
        const frame = await PageService.getFrame(page, SelectorConst.IFRAME);

        // Wait for the iframe to load
        logger.info("Waiting for #app");
        await frame.waitForSelector("#app");
        logger.info("Found #app");

        // Skip the intro
        logger.info("Skipping intro");
        await PageService.click(frame, "#app > div > section.root.intro > section > div.steps-container > div.step.active-step > section > div > div");
        await PageService.click(frame, "#app > div > section.root.intro > section > div.steps-container > div.step.active-step > section > div.btn-container > div");
        logger.info("Skipped intro");

        // Click "Start" button
        logger.info("Clicking start button");
        await PageService.click(frame, "#app > div > div.root.home-page.medium > div.info-container > div");
        logger.info("Clicked start button");
    }
};

export default TimeFarmService;
