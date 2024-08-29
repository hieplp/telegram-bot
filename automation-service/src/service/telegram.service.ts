import {Browser} from "puppeteer";
import Strings from "../util/strings";

const SELECTOR_OPEN_IN_WEB = "body > div.tgme_page_wrap > div.tgme_body_wrap > div > div.tgme_page_action.tgme_page_web_action > a";
const SELECTOR_CONFIRMATION = "body > div.popup.popup-peer.popup-confirmation.active > div > div.popup-buttons > button:nth-child(1)";
const SELECTOR_IFRAME = "body > div.popup.popup-payment.popup-payment-verification.popup-web-app.active > div > div.popup-body > iframe";

const TelegramService = {
    getQueryId: async (browser: Browser, url: string) => {
        // All pages
        const pages = await browser.pages();

        // First page
        const page = pages.at(0);

        if (!page) {
            return "";
        }

        //
        await page.goto(url);

        //
        await page.waitForSelector(SELECTOR_OPEN_IN_WEB);
        await page.click(SELECTOR_OPEN_IN_WEB);

        //
        await page.waitForSelector(SELECTOR_CONFIRMATION);
        await page.click(SELECTOR_CONFIRMATION);

        //
        await page.waitForSelector(SELECTOR_IFRAME);

        //
        const frameSrc = await page.evaluate(() => {
            const iframe = Array.from(document.getElementsByTagName("iframe"))
                .find(iframe => iframe.src.includes("https"));
            return iframe?.src;
        });

        //
        let uri = decodeURI(Strings.substring(frameSrc, "tgWebAppData=", "&tgWebAppVersion="));
        uri = uri.replace(/%3D/g, "=");

        return uri;
    }
};

export default TelegramService;