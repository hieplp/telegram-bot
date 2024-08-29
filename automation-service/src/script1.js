const searchIframeAndCopy = () => {
    const t = setInterval((() => {
        const e = Array.from(document.getElementsByTagName("iframe"))
            .find((t => t.src.includes("https://mini-app.tomarket.ai/#")));
        if (e) {
            clearInterval(t);
            const a = e.src.replace("https://mini-app.tomarket.ai/#tgWebAppData=", "");
            console.log(a);
            // navigator.clipboard.writeText(a).then((() => {
            //     alert("Init Data successfully copied to clipboard! Paste into @Tomarket_ai_bot bot.")
            // }))["catch"]((() => {
            //     alert("Copy the following Init Data manually:\n\n" + a)
            // }))
        }
    }), 1e3)
};
alert("Please run your Tomarket bot. Init Data will be automatically copied to the clipboard when the Tomarket bot is run."), searchIframeAndCopy();
