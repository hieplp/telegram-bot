import TableLayout from "@/shared/layout-components/layout/TableLayout";
import React from "react";
import GameProfile from "@/shared/types/game-profile.t";
import DateUtil from "@/shared/utils/date.util";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface StatusCellProps {
  status?: string,
}

const StatusCell = ({
                      status
                    }: StatusCellProps) => {

  switch (status) {
    case "done":
      return (
        <span className="badge text-success bg-success/10">Done</span>
      )
    case "pending":
      return (
        <span className="badge text-info bg-info/10">Not yet</span>
      )
    case "require-update":
      return (
        <span className="badge text-warning bg-warning/10">Require Update</span>
      )
    case "error":
      return (
        <span className="badge text-danger bg-danger/10">Error</span>
      )
    default:
      return (
        <span className="badge text-primary bg-primary/10">Loading...</span>
      )
  }
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface GameProfileTableProps {
  profiles: GameProfile[],
  currentPage: number,
}

export default function GameProfileTable({
                                           profiles,
                                           currentPage,
                                         }: GameProfileTableProps) {

  const getRowIndex = (index: number) => {
    return index + 1 + ((currentPage - 1) * 10)
  }

  return (
    <TableLayout>
      <thead>
      <tr>
        <th scope="row" className="!ps-6">
          <input
            className="form-check-input"
            type="checkbox"
            defaultValue=""
            aria-label="..."
          />
        </th>
        <th scope="col" className="text-center">#</th>
        <th scope="col" className="text-center">Phone</th>
        <th scope="col" className="text-center">Status</th>
        <th scope="col" className="text-center">Updated At</th>
        {/*<th scope="col" className="text-center">Action</th>*/}
      </tr>
      </thead>

      <tbody>
      {profiles.map((profile, index) => (
        <tr
          className="border-t hover:bg-gray-200 dark:hover:bg-light"
          key={profile.profile.profileId}
        >
          <td className="!ps-6">
            <input
              className="form-check-input"
              type="checkbox"
              aria-label="..."
              defaultValue=""
              defaultChecked
            />
          </td>
          <td className="">
            {getRowIndex(index)}
          </td>
          <td className="">
            {profile.profile.phoneNumber}
          </td>
          <td className="">
            <StatusCell
              status={profile.status}
            />
          </td>
          <td className="">
            {DateUtil.toFormattedString(profile.lastModifiedAt)}
          </td>
        </tr>
      ))}
      </tbody>
    </TableLayout>
  )
}
