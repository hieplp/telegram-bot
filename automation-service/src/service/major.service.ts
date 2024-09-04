import {Page} from "puppeteer";
import GameType from "../type/game.type";
import PageService from "./page.service";
import SelectorConst from "../constant/SelectorConst";
import ThreadUtil from "../util/thread";

const MajorService = {
    async loginFirstTime(page: Page, game: GameType) {
        // Go to the url with ref link
        await PageService.goto(page, game.url);

        // Click one in web button
        await PageService.click(page, SelectorConst.OPEN_IN_WEB);

        //
        await PageService.waitForSelector(page, SelectorConst.CONFIRMATION, 0);

        // Click confirm button
        await PageService.click(page, SelectorConst.CONFIRMATION);

        // Wait for the iframe to load
        await PageService.waitForSelector(page, SelectorConst.IFRAME, 30 * 60);

        // Get the iframe
        const frame = await PageService.getFrame(page, SelectorConst.IFRAME);

        await frame.waitForSelector("#root");

        //
        const NEXT_BTN = "#root > div > div > div.px-8.mb-\\[44px\\] > div";
        await PageService.click(frame, NEXT_BTN);

        //
        await PageService.click(
            frame,
            "#root > div > div > div > div > div.top-0.left-0.h-dvh.w-dvw.z-\\[2\\].fixed > div > div.container.false > div",
        );

        //
        await PageService.click(
            frame,
            "#root > div > div > div > div > footer > a:nth-child(1)",
            5, 10
        );

        //
        await PageService.click(
            frame,
            "#root > div > div > div > div > div.min-page-content-height > div:nth-child(5) > div.mx-4.rounded-2xl.tg-bg.py-\\[4px\\] > div > div:nth-child(2)",
            5, 10
        );

        //
        await PageService.click(
            frame,
            "#root > div > div > div > div > div:nth-child(2) > div > div.mt-6.flex.flex-col.gap-\\[8px\\] > div._button_l68gw_1",
            5, 10
        );

        //
        await PageService.click(
            page,
            "#column-center > div > div > div.sidebar-header.topbar.has-avatar.is-pinned-message-shown > div.chat-info-container > div.chat-utils > button.btn-primary.btn-color-primary.chat-join.rp",
            5, 10
        );

        //
        await PageService.click(
            frame,
            "#root > div > div > div > div > div:nth-child(2) > div > div.mt-6.flex.flex-col.gap-\\[8px\\] > div.h-\\[50px\\].px-6.flex.relative.items-center.justify-center.w-full.rounded-xl.button-bg-opacity.overflow-hidden.cursor-pointer.undefined",
            5, 10
        );

    }
};

export default MajorService;