import TableLayout from "@/shared/layout-components/layout/TableLayout";
import React from "react";
import GameProfile from "@/shared/types/game-profile.t";
import DateUtil from "@/shared/utils/date.util";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface StatusCellProps {
  profileId?: string,
  profileIndex?: number,
  processingProfileId?: string,
  processingProfileIndex?: number,
}

const StatusCell = ({
                      profileId,
                      profileIndex,
                      processingProfileId,
                      processingProfileIndex
                    }: StatusCellProps) => {

  if (!processingProfileId || !profileIndex || !processingProfileIndex || (profileIndex < processingProfileIndex)) {
    return (
      <td className="text-center">
        <span className="badge bg-warning">Not yet</span>
      </td>
    )
  }

  if (profileId === processingProfileId) {
    return (
      <td className="text-center">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </td>
    )
  }

  return (
    <td className="text-center">
      <span className="badge bg-success">Done</span>
    </td>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface GameProfileTableProps {
  profiles: GameProfile[],
  currentPage: number,
  processingProfileId?: string,
  processingProfileIndex?: number,
}

export default function GameProfileTable({
                                           profiles,
                                           currentPage,
                                           processingProfileId,
                                           processingProfileIndex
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
              profileId={profile.profile.profileId}
              profileIndex={getRowIndex(index)}
              processingProfileId={processingProfileId}
              processingProfileIndex={processingProfileIndex}
            />
          </td>
          <td className="">
            {DateUtil.toFormattedString(profile.profile.updatedAt)}
          </td>
        </tr>
      ))}
      </tbody>
    </TableLayout>
  )
}
