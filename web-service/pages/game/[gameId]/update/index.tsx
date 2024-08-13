import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useMemo, useState} from "react";
import {AdditionalInformationForm} from "@/pages/game/create/_components/AdditionalInformationForm";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import CreateForm, {GameFormData} from "@/pages/game/create/_components/CreateForm";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import GameType from "@/shared/constants/GameType";
import {useRouter} from "next/router";
import GameService from "@/services/game.service";
import ToastUtil from "@/shared/utils/toast.util";
import GameUtil from "@/shared/utils/game.util";
import GameStatus from "@/shared/constants/GameStatus";
import CreateBotForm from "@/pages/game/create/_components/CreateBotForm";
import QueryIdType from "@/shared/constants/QueryIdType";

const GameUpdate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  const [data, setData] = useState<GameFormData>({
    name: "",
    description: "",
    type: GameType.TELEGRAM,
    refLink: "",
    durationInSecs: 0,
    additionalInfo: {},
    status: GameStatus.ACTIVE,
    botPeer: "",
    botUrl: "",
    botRef: "",
    queryIdType: QueryIdType.QUERY,
    fileConfigName: ""
  })

  const [additionalData, setAdditionalData] = useState<{ key: string, value: any }[]>([]);

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const gameId = router.query.gameId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const typeOptions = useMemo(() => {
    return Object.values(GameType).map((value) => ({value: value, label: value}))
  }, []);

  const queryIdOptions = useMemo(() => {
    return Object.values(QueryIdType).map((value) => ({value: value, label: value}))
  }, []);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!gameId) {
      return;
    }
    handleGetGame();
  }, [gameId])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetGame = () => {
    GameService.getGame(gameId)
      .then((game) => {
        setData({
          name: game.name,
          description: game.description,
          type: game.type,
          refLink: game.refLink,
          durationInSecs: game.durationInSecs,
          status: game.status,
          botPeer: game.botPeer,
          botUrl: game.botUrl,
          botRef: game.botRef,
          fileConfigName: game.fileConfigName,
        })

        setAdditionalData(GameUtil.toArray(game.additionalInfo));
      })
      .catch((error) => ToastUtil.error(error))
  }

  const handleUpdate = () => {
    setLoading(true);
    GameService.update(gameId, {
      ...data,
      additionalInfo: GameUtil.toObject(additionalData)
    })
      .then(() => {
        ToastUtil.success("Game updated successfully");
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  return (
    <Fragment>
      <Seo title={"Game"}/>
      <PageHeader
        currentPage={"Game"}
        mainPage={"Game"}
        activePage={"Games"}
        activePageLink={PathConst.GAME.LIST}
      />

      <AdditionalInformationForm
        data={additionalData}
        setData={setAdditionalData}
      />

      <CreateBotForm
        data={data}
        setData={setData}
        disabled={loading}
        queryIdOptions={queryIdOptions}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Game
          </div>
        </div>

        <div className="box-body">
          <CreateForm
            data={data}
            setData={setData}
            typeOptions={typeOptions}
          />
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Update"}
            onClick={handleUpdate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

GameUpdate.layout = LayoutConst.CONTENT;

export default GameUpdate;
