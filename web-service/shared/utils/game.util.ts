const GameUtil = {
  toArray: (obj: any): { key: string, value: any }[] => {
    return Object.entries(obj).map(([key, value]) => ({key, value}));
  },

  toObject: (list: any[]) => {
    return list
      .filter(item => item.key && item.value)
      .reduce((acc, item) => {
        // @ts-ignore
        acc[item.key] = item.value; // Convert array to object
        return acc;
      }, {});
  }
}

export default GameUtil;
