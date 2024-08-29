const Strings = {
    substring: (str: string | undefined, start: string, end: string) => {
        if (!str) return "";

        const startIndex = str.indexOf(start);
        if (startIndex === -1) return  "";

        const endIndex = str.indexOf(end, startIndex + start.length);
        if (endIndex === -1) return  "";

        return str.substring(startIndex + start.length, endIndex);
    }

}

export default Strings;