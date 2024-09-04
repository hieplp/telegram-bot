import {ElementHandle, Frame, Page} from "puppeteer";
import ThreadUtil from "../util/thread";
import logger from "../util/logger";

const PageService = {

    closeOtherTabs: async (page: Page): Promise<void> => {
        // Close other tabs. Except this tab
        logger.debug("Closing other tabs");
        const pages = await page.browser().pages();
        for (const p of pages) {
            if (p !== page) {
                await p.close();
            }
        }
        await ThreadUtil.sleep(5);
        logger.debug("Closed other tabs");
    },

    goto: async (page: Page, url: string, timeout?: number, waitTimeout?: number): Promise<void> => {
        try {
            logger.debug("Going to url: " + url);
            await page.goto(url, {
                waitUntil: "load",
                timeout: 0
                // timeout: waitTimeout ? waitTimeout * 1000 : 30000
            });
            await ThreadUtil.sleep(timeout ?? 5);
            logger.debug("Went to url: " + url);
        } catch (e) {
            logger.error("Error going to url: " + url + " with error: " + e);
        }
    },

    click: async (page: Page | Frame, selector: string, timeout?: number, waitTimeout?: number): Promise<void> => {
        try {
            logger.debug("Clicking on selector: " + selector);
            await page.waitForSelector(selector, {
                timeout: waitTimeout ? waitTimeout * 1000 : 30000
            });
            await page.click(selector);
            await ThreadUtil.sleep(timeout ?? 5);
            logger.debug("Clicked on selector: " + selector);
        } catch (e) {
            logger.error("Error clicking on selector: " + selector + " with error: " + e);
        }
    },

    clickEvaluate: async (page: Page, selector: string, timeout?: number): Promise<void> => {
        try {
            logger.debug("Clicking on selector: " + selector);
            await page.waitForSelector(selector);
            await page.evaluate((selector) => {
                const element: HTMLElement = document.querySelector(selector) as HTMLElement;
                if (element) {
                    element.click();
                }
            }, selector);
            await ThreadUtil.sleep(timeout ?? 5);
            logger.debug("Clicked on selector: " + selector);
        } catch (e) {
            logger.error("Error clicking on selector: " + selector + " with error: " + e);
        }
    },

    clickEvaluateClass: async (page: Page,
                               className: string,
                               timeout?: number): Promise<void> => {
        try {
            logger.debug("Clicking on class: " + className);
            await page.evaluate((className) => {
                const elements = document.getElementsByClassName(className);
                const element = elements[0] as HTMLElement;
                if (element) {
                    element.click();
                }
            }, className);
            await ThreadUtil.sleep(timeout ?? 5);
            logger.debug("Clicked on class: " + className);
        } catch (e) {
            logger.error("Error clicking on class: " + className + " with error: " + e);
        }
    },

    waitForSelector: async (page: Page | Frame, selector: string, timeout?: number): Promise<void> => {
        try {
            logger.debug("Waiting for selector: " + selector);
            await page.waitForSelector(selector, {
                timeout: timeout ? timeout * 1000 : 30000
            });
            logger.debug("Waited for selector: " + selector);
        } catch (e) {
            logger.error("Error waiting for selector: " + selector + " with error: " + e);
        }
    },

    getFrame: async (page: Page, selector: string): Promise<Frame> => {
        logger.debug("Getting frame with selector: " + selector);
        const frameHandler = await page.$(selector);
        if (!frameHandler) {
            throw new Error("Frame not found");
        }
        const frame = await frameHandler.contentFrame();
        if (!frame) {
            throw new Error("Content frame not found");
        }
        logger.debug("Got frame with selector: " + selector);
        return frame;
    }

};
export default PageService;
