import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import Game from "@/shared/types/game.t";
import Pagination from "@/shared/layout-components/pagination";
import GameTable from "@/pages/game/list/_components/GameTable";
import ToastUtil from "@/shared/utils/toast.util";
import GameService from "@/services/game.service";
import SearchBox from "@/pages/game/list/_components/SearchBox";
import SearchParams from "@/pages/game/list/_type/search-params";

const GameList = () => {

  const [searchParams, setSearchParams] = useState<SearchParams>({
    name: "",
  });

  const [games, setGames] = useState<Game[]>([])

  const [totalGames, setTotalGames] = useState(0)

  const [currentPage, setCurrentPage] = useState(1);

  const [loading, setLoading] = useState(false);

  useEffect(() => {
    handleSearch();
  }, [currentPage, searchParams.name])

  const handleSearch = () => {
    setLoading(true);
    GameService.getGames({
      pageNo: currentPage,
      pageSize: 10,
      ...searchParams
    })
      .then((data) => {
        setGames(data.list)
        setTotalGames(data.total)
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  };

  const updateSearchParam = (key: string, value: string) => {
    setSearchParams({
      ...searchParams,
      [key]: value
    })
  };

  return (
    <Fragment>
      <Seo title={"Games"}/>
      <PageHeader
        currentPage={"Games"}
        activePage={"Games"}
        activePageLink={PathConst.GAME.LIST}
        mainPage={"Game"}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            All games
          </div>

          <SearchBox
            refresh={handleSearch}
            searchParams={searchParams}
            updateSearchParam={updateSearchParam}
          />
        </div>

        <div className="box-body !p-0">
          <GameTable
            games={games}
            currentPage={currentPage}
          />
        </div>

        <div className="box-footer border-t-0">
          <Pagination
            total={totalGames}
            currentPage={currentPage}
            setCurrentPage={setCurrentPage}
            pageSize={10}
          />
        </div>

      </FullWidthLayout>

    </Fragment>
  )
}

GameList.layout = LayoutConst.CONTENT;

export default GameList;
