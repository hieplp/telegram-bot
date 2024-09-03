import {Page} from "puppeteer";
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

    goto: async (page: Page, url: string, timeout?: number): Promise<void> => {
        logger.debug("Going to url: " + url);
        await page.goto(url);
        await ThreadUtil.sleep(timeout ?? 5);
        logger.debug("Went to url: " + url);
    },

    click: async (page: Page, selector: string, timeout?: number): Promise<void> => {
        try {
            logger.debug("Clicking on selector: " + selector);
            await page.waitForSelector(selector);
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
    }
};
export default PageService;
