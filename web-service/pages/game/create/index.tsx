import LayoutConst from "@/shared/constants/LayoutConst";
import React, {Fragment, useMemo, useState} from "react";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import Seo from "@/shared/layout-components/seo/seo";
import CreateForm, {GameFormData} from "@/pages/game/create/_components/CreateForm";
import {useRouter} from "next/router";
import GameType from "@/shared/constants/GameType";
import {AdditionalInformationForm} from "@/pages/game/create/_components/AdditionalInformationForm";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import GameService from "@/services/game.service";
import ToastUtil from "@/shared/utils/toast.util";
import CreateBotForm from "@/pages/game/create/_components/CreateBotForm";
import QueryIdType from "@/shared/constants/QueryIdType";

const GameCreate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  const [data, setData] = useState<GameFormData>({
    name: "",
    description: "",
    type: GameType.TELEGRAM,
    refLink: "",
    durationInSecs: 0,
    additionalInfo: {}
  })

  const [additionalData, setAdditionalData] = useState<{ key: string, value: any }[]>([]);

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const typeOptions = useMemo(() => {
    return Object.values(GameType).map((value) => ({value: value, label: value}))
  }, []);

  const queryIdOptions = useMemo(() => {
    return Object.values(QueryIdType).map((value) => ({value: value, label: value}))
  }, []);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {

    const filteredAndConvertedData = additionalData
      .filter(item => item.key && item.value) // Filter out invalid data
      .reduce((acc, item) => {
        // @ts-ignore
        acc[item.key] = item.value; // Convert array to object
        return acc;
      }, {});

    setLoading(true);
    GameService.create({
      ...data,
      additionalInfo: filteredAndConvertedData
    })
      .then(() => {
        ToastUtil.success("Game created successfully");
        router.push(PathConst.GAME.LIST).then(() => {
        });
      })
      .catch((error) => {
        ToastUtil.error(error);
      })
      .finally(() => setLoading(false));
  }

  return (
    <Fragment>
      <Seo title={"Create Game"}/>
      <PageHeader
        currentPage={"Create Game"}
        mainPage={"Create Game"}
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
            label={"Create"}
            onClick={handleCreate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

GameCreate.layout = LayoutConst.CONTENT;

export default GameCreate;
