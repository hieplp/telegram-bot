import React, {useEffect, useState} from "react";
import StatisticWidget from "@/shared/layout-components/widget/StatisticWidget";
import GameProfileService, {GameProfileStatisticRes} from "@/services/game-profile.service";

interface GameProfileStatisticWidgetProps {
  gameId: string;
}

export default function GameProfileStatisticWidget({
                                                     gameId
                                                   }: GameProfileStatisticWidgetProps) {

  const [statistic, setStatistic] = useState<GameProfileStatisticRes>({
    total: 0,
    active: 0,
    inactive: 0,
  });

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!gameId) {
      return;
    }
    handleGetStatistic();
  }, [gameId]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetStatistic = () => {
    setLoading(true);
    GameProfileService.getStatistics(gameId)
      .then((res) => setStatistic(res))
      .catch((err) => console.error(err))
      .finally(() => setLoading(false));
  }

  return (
    <div className="grid grid-cols-3 gap-2">
      <StatisticWidget
        title={"All"}
        value={statistic.total}
        icon={"ri-cloud-fill"}
        iconClassName={"bg-primary/10 !text-primary"}
        link={`/game/${gameId}/profile`}
      />

      <StatisticWidget
        title={"Active"}
        value={statistic.active}
        icon={"ri-heart-fill"}
        iconClassName={"bg-success/10 !text-success"}
        link={`/game/${gameId}/profile`}
      />

      <StatisticWidget
        title={"Inactive"}
        value={statistic.inactive}
        icon={"ri-dislike-fill"}
        iconClassName={"bg-danger/10 !text-danger"}
        link={`/game/${gameId}/profile`}
      />
    </div>
  )
}
