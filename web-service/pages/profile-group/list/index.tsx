import LayoutConst from "@/shared/constants/LayoutConst";
import Group from "@/shared/types/group.t";
import React, {Fragment, useEffect, useState} from "react";
import GroupService from "@/services/group.service";
import ToastUtil from "@/shared/utils/toast.util";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import Pagination from "@/shared/layout-components/pagination";
import GroupTable from "@/pages/profile-group/list/_components/GroupTable";
import SearchBox from "@/pages/profile-group/list/_components/SearchBox";

const GroupList = () => {

  const [groups, setGroups] = useState<Group[]>([]);

  const [totalGroups, setTotalGroups] = useState<number>(0);

  const [currentPage, setCurrentPage] = useState<number>(1);

  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    handleSearch();
  }, [currentPage])

  const handleSearch = () => {
    setLoading(true)
    GroupService.getGroups({
      pageNo: currentPage,
      pageSize: 10
    })
      .then((data) => {
        setGroups(data.list)
        setTotalGroups(data.total)
      })
      .catch((error) => {
        ToastUtil.error(error)
      })
      .finally(() => {
        setLoading(false)
      });
  }

  return (
    <Fragment>
      <Seo title={"Groups"}/>
      <PageHeader
        currentPage={"Groups"}
        activePage={"Groups"}
        activePageLink={PathConst.PROFILE_GROUP.LIST}
        mainPage={"Group"}
      />

      {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
      {/* Page Content */}
      {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
      <FullWidthLayout>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Header */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-header justify-between">
          <div className="box-title">
            All Groups
          </div>

          <SearchBox
            refresh={handleSearch}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-body !p-0">
          <GroupTable
            groups={groups}
            currentPage={currentPage}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Footer */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-footer border-t-0">
          <Pagination
            total={totalGroups}
            currentPage={currentPage}
            setCurrentPage={setCurrentPage}
            pageSize={10}
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

GroupList.layout = LayoutConst.CONTENT;

export default GroupList;
