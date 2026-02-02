// Utility functions to parse backend travel response

export const parseBackendResponse = (data) => {
    if (!data) return null;

    return {
        activities: parseActivities(data.activity),
        accommodations: parseAccommodations(data.accommodation),
        transportation: parseTransportation(data.transportation),
        status: data.status
    };
};

export const parseActivities = (activityData) => {
    if (!activityData) return [];

    const allActivities = [];

    Object.keys(activityData).forEach(category => {
        const categoryData = activityData[category];
        if (categoryData?.attractions && Array.isArray(categoryData.attractions)) {
            categoryData.attractions.forEach(attraction => {
                allActivities.push({
                    id: `${category}-${attraction.name}`,
                    category: category,
                    name: attraction.name,
                    description: attraction.description,
                    location: attraction.location,
                    priceInfo: attraction.priceInfo,
                    hours: attraction.hours,
                    url: attraction.url,
                    rating: attraction.rating
                });
            });
        }
    });

    return allActivities;
};

export const parseAccommodations = (accommodationData) => {
    if (!accommodationData || !Array.isArray(accommodationData)) return [];

    const hotels = [];

    accommodationData.forEach(provider => {
        if (provider?.entries && Array.isArray(provider.entries)) {
            provider.entries.forEach(entry => {
                if (entry.key === 'hotel' && entry.value) {
                    const hotelDataStr = entry.value;
                    const hotelsMatch = hotelDataStr.match(/hotels=\[(.*?)]s*\)/s);

                    if (hotelsMatch) {
                        const hotelsStr = hotelsMatch[1];
                        const hotelMatches = hotelsStr.matchAll(/CleanedHotel{([^}]+)}/g);

                        for (const match of hotelMatches) {
                            const hotelStr = match[1];
                            const hotel = {};

                            const nameMatch = hotelStr.match(/name='([^']+)'/);
                            if (nameMatch) hotel.name = nameMatch[1];

                            const urlMatch = hotelStr.match(/url='([^']+)'/);
                            if (urlMatch) hotel.url = urlMatch[1];

                            const rateMatch = hotelStr.match(/ratePerNight='([^']+)'/);
                            if (rateMatch) hotel.ratePerNight = rateMatch[1];

                            const totalMatch = hotelStr.match(/totalRate='([^']+)'/);
                            if (totalMatch) hotel.totalRate = totalMatch[1];

                            const ratingMatch = hotelStr.match(/rating='([^']+)'/);
                            if (ratingMatch) hotel.rating = ratingMatch[1];

                            const checkInMatch = hotelStr.match(/checkInTime='([^']+)'/);
                            if (checkInMatch) hotel.checkInTime = checkInMatch[1];

                            const checkOutMatch = hotelStr.match(/checkOutTime='([^']+)'/);
                            if (checkOutMatch) hotel.checkOutTime = checkOutMatch[1];

                            const coordsMatch = hotelStr.match(/gpsCoordinates=\(([^)]+)\)/);
                            if (coordsMatch) {
                                const [lat, lng] = coordsMatch[1].split(',').map(s => s.trim());
                                hotel.coordinates = { lat: parseFloat(lat), lng: parseFloat(lng) };
                            }

                            if (hotel.name) {
                                hotels.push(hotel);
                            }
                        }
                    }
                }
            });
        }
    });

    return hotels;
};

export const parseTransportation = (transportationData) => {
    if (!transportationData?.entries) return {};

    const transportModes = {};

    transportationData.entries.forEach(entry => {
        const mode = entry.key;
        const value = entry.value;

        if (!value || value === '[]') return;

        if (mode === 'flight') {
            try {
                let parsedValue;

                if (typeof value === 'string' && value.startsWith('[FlightAgentResponse')) {
                    const flightMatch = value.match(/FlightAgentResponse\(message=(.*?), flightDetails=(.*)\)]?$/s);
                    if (flightMatch) {
                        const message = flightMatch[1] === 'null' ? null : flightMatch[1];
                        const flightDetails = flightMatch[2];

                        transportModes['flights'] = {
                            message: message,
                            flightDetails: flightDetails,
                            isStructured: false
                        };
                    }
                } else {
                    if (typeof value === 'string') {
                        parsedValue = JSON.parse(value);
                    } else {
                        parsedValue = value;
                    }

                    if (Array.isArray(parsedValue) && parsedValue.length > 0) {
                        const flightResponse = parsedValue[0];
                        transportModes['flights'] = {
                            message: flightResponse.message || null,
                            flightDetails: flightResponse.flightDetails,
                            isStructured: true
                        };
                    } else if (parsedValue.message !== undefined || parsedValue.flightDetails !== undefined) {
                        transportModes['flights'] = {
                            message: parsedValue.message || null,
                            flightDetails: parsedValue.flightDetails,
                            isStructured: true
                        };
                    }
                }
            } catch (e) {
                console.warn('Failed to parse flight data:', e);
                const flightMatch = value.match(/FlightAgentResponse\(message=(.*?), flightDetails=(.*)\)]?$/s);
                if (flightMatch) {
                    const message = flightMatch[1] === 'null' ? null : flightMatch[1];
                    const flightDetails = flightMatch[2];

                    transportModes['flights'] = {
                        message: message,
                        flightDetails: flightDetails,
                        isStructured: false
                    };
                }
            }
        }
        else {
            const directionsMatch = value.match(/DirectionsAgentResponse\(message=(.*?), directions=GoogleDirectionsResponse\(status=([^,]+), error=(.*?), routes=\[(.*?)]\)\)/s);
            if (directionsMatch) {
                const message = directionsMatch[1] === 'null' ? null : directionsMatch[1];
                const status = directionsMatch[2];
                const error = directionsMatch[3];
                const routes = directionsMatch[4];

                transportModes[mode] = {
                    message: message,
                    status: status,
                    error: error,
                    routes: routes ? routes.split(',') : []
                };
            }
        }
    });

    return transportModes;
};

export const groupActivitiesByCategory = (activities) => {
    return activities.reduce((acc, activity) => {
        if (!acc[activity.category]) {
            acc[activity.category] = [];
        }
        acc[activity.category].push(activity);
        return acc;
    }, {});
};

export const sortHotelsByPrice = (hotels, ascending = true) => {
    return [...hotels].sort((a, b) => {
        const priceA = parseFloat(a.ratePerNight.replace(/[^0-9.-]+/g, ""));
        const priceB = parseFloat(b.ratePerNight.replace(/[^0-9.-]+/g, ""));
        return ascending ? priceA - priceB : priceB - priceA;
    });
};