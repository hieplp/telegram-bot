import React, {Fragment, useEffect, useState} from "react";
import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import Game from "@/shared/types/game.t";
import GameService from "@/services/game.service";
import {useRouter} from "next/router";
import ToastUtil from "@/shared/utils/toast.util";
import OverviewGame from "@/pages/game/[gameId]/_components/OverviewGame";
import OverviewAdditionalInformation from "@/pages/game/[gameId]/_components/OverviewAdditionalInformation";
import GameUtil from "@/shared/utils/game.util";
import GameProfileStatisticWidget from "@/pages/game/[gameId]/_components/GameProfileStatisticWidget";

const GameDetail = () => {

  const [game, setGame] = useState<Game>();

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const gameId = router.query.gameId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!gameId) {
      return;
    }
    handleGetGame();
  }, [gameId]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetGame = () => {
    setLoading(true);
    GameService.getGame(gameId)
      .then((response) => setGame(response))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  return (
    <Fragment>
      <Seo title={"Game"}/>
      <PageHeader
        currentPage={"Game"}
        mainPage={"Game"}
        activePage={"Games"}
        activePageLink={PathConst.GAME.LIST}
      />

      {game && (
        <Fragment>
          <OverviewGame game={game}/>

          {game.additionalInfo && (
            <OverviewAdditionalInformation data={GameUtil.toArray(game.additionalInfo)}/>
          )}

          <GameProfileStatisticWidget gameId={gameId}/>

        </Fragment>
      )}

    </Fragment>
  )
}

GameDetail.layout = LayoutConst.CONTENT;

export default GameDetail;
