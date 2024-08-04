import React, {useState} from "react";
import AddIcon from "@/shared/layout-components/icon/AddIcon";
import UiDropdown from "@/shared/layout-components/dropdown/ui-dropdown";
import Link from "next/link";
import PathConst from "@/shared/constants/PathConst";
import SearchParams from "@/pages/profile/list/_type/search-params";

interface SearchBoxProps {
  refresh?: () => void,
  searchParams: SearchParams;
  updateSearchParam: (key: string, value: any) => void;
}

export default function SearchBox({
                                    refresh,
                                    searchParams,
                                    updateSearchParam
                                  }: SearchBoxProps) {

  const [sort, setSort] = useState("created_at")

  const SORT_OPTIONS = [
    {
      label: "Created Date ASC",
      value: "created_at_asc"
    },
    {
      label: "Created Date DESC",
      value: "created_at_desc"
    }
  ]

  return (
    <div className="flex flex-wrap gap-2">

      <button
        className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
        onClick={refresh}
      >
        <i className="ri-refresh-line align-middle"></i>
        Refresh
      </button>

      <Link
        className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
        href={PathConst.PROFILE.BULK_CREATE}
      >
        <AddIcon/> Bulk Create
      </Link>

      <Link
        className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
        href={PathConst.PROFILE.CREATE}
      >
        <AddIcon/> Create
      </Link>

      <div>
        <input
          className="form-control form-control-sm"
          type="text"
          placeholder="Search Here"
          aria-label=".form-control-sm example"
          value={searchParams.phoneNumber}
          onChange={(e) => updateSearchParam("phoneNumber", e.target.value)}
        />
      </div>

      <UiDropdown
        currentValue={sort}
        setCurrentValue={setSort}
        label={"Sort By"}
        options={SORT_OPTIONS}
      />
    </div>
  );
}
