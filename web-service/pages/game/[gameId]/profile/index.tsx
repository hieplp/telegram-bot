import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import SearchBox from "@/pages/game/[gameId]/profile/_components/SearchBox";
import GameProfile from "@/shared/types/game-profile.t";
import GameProfileService from "@/services/game-profile.service";
import ToastUtil from "@/shared/utils/toast.util";
import {useRouter} from "next/router";
import GameProfileTable from "@/pages/game/[gameId]/profile/_components/GameProfileTable";
import Pagination from "@/shared/layout-components/pagination";
import SearchParams from "@/pages/game/[gameId]/profile/_type/search-params";

const GameProfileList = () => {

  const [searchParams, setSearchParams] = useState<SearchParams>({
    phoneNumber: "",
  });

  const [profiles, setProfiles] = useState<GameProfile[]>([])

  const [totalProfiles, setTotalProfiles] = useState(0)

  const [currentPage, setCurrentPage] = useState(1);

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const gameId = router.query.gameId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    handleSearch();
  }, [currentPage, gameId]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleSearch = () => {

    if (!gameId) {
      router.push(PathConst.GAME.LIST).then(() => ToastUtil.error("Game not found"));
      return;
    }

    setLoading(true);
    GameProfileService.getProfiles(gameId, {
      pageNo: currentPage,
      pageSize: 10,
      ...searchParams
    })
      .then((data) => {
        setProfiles(data.list)
        setTotalProfiles(data.total)
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  const handleSaveAll = () => {
    const data = profiles
      .filter((profile) => profile.profile && profile.profile.profileId)
      .map((profile) => ({
        profileId: profile.profile.profileId,
        queryId: profile.queryId
      }));

    setLoading(true);
    GameProfileService.saveProfiles(gameId, data)
      .then(() => ToastUtil.success("Profiles saved successfully"))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  const updateSearchParam = (key: string, value: string) => {
    setSearchParams({
      ...searchParams,
      [key]: value
    })
  }

  return (
    <Fragment>
      <Seo title={"Game Profiles"}/>
      <PageHeader
        currentPage={"Game Profiles"}
        mainPage={"Profiles"}
        activePage={"Games"}
        activePageLink={PathConst.GAME.LIST}
      />

      <FullWidthLayout>

        <div className="box-header justify-between">
          <div className="box-title">
            Profiles
          </div>

          <SearchBox
            refresh={handleSearch}
            saveAll={handleSaveAll}
            searchParams={searchParams}
            updateSearchParam={updateSearchParam}
          />
        </div>

        <div className="box-body !p-0">
          <GameProfileTable
            profiles={profiles}
            setProfiles={setProfiles}
            currentPage={currentPage}
            disabled={loading}
          />
        </div>

        <div className="box-footer border-t-0">
          <Pagination
            total={totalProfiles}
            currentPage={currentPage}
            setCurrentPage={setCurrentPage}
            pageSize={10}
          />
        </div>

      </FullWidthLayout>
    </Fragment>
  )
}

GameProfileList.layout = LayoutConst.CONTENT;

export default GameProfileList;
