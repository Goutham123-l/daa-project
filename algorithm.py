import heapq

def dijkstra(graph, start):
    distance = {node: float('inf') for node in graph}
    came_from = {node: None for node in graph}
    visited = set()

    distance[start] = 0
    queue = [(0, start)]  # (distance, node)

    while queue:
        current_dist, current = heapq.heappop(queue)

        if current in visited:
            continue
        visited.add(current)

        for neighbor, weight in graph.get(current, []):
            new_dist = distance[current] + weight
            if new_dist < distance[neighbor]:
                distance[neighbor] = new_dist
                came_from[neighbor] = current
                heapq.heappush(queue, (new_dist, neighbor))

    return distance, came_from


def get_path(came_from, target):
    path = []
    current = target
    while current is not None:
        path.append(current)
        current = came_from.get(current)
    path.reverse()
    return path