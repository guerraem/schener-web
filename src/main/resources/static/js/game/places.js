/** Names for the places of the table, to compare them and to find them in the page. */

export const cellKey = ({ row, column }) => `cell-${row}-${column}`;
export const spotKey = ({ side, column }) => `spot-${side}-${column}`;
